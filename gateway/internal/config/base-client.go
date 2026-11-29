package config

import (
	"crypto/tls"
	"crypto/x509"
	"errors"
	"fmt"
	"net"
	"os"
	"strconv"
	"time"

	"github.com/spf13/viper"
)

// Client — базовые настройки подключения к нижележащему gRPC-сервису.
type Client struct {
	Host string
	Port int

	ServerName string

	Timeout    time.Duration
	TLS        *tls.Config
	TLSEnabled bool
}

func (c *Client) BuildAddress() string {
	return net.JoinHostPort(c.Host, strconv.Itoa(c.Port))
}

func (c *Client) Validate() error {
	switch {
	case c.Timeout <= 0:
		return wrapValidationError("client", errors.New("timeout cannot be zero"))
	case c.Host == "":
		return wrapValidationError("client", errors.New("host cannot be empty"))
	case c.Port < 1 || c.Port > 65535:
		return wrapValidationError("client", errors.New("port cannot be zero"))
	case c.TLSEnabled && (c.TLS == nil || c.ServerName == ""):
		return wrapValidationError("client", errors.New("tls config and server_name are required when tls is enabled"))
	default:
		return nil
	}
}

func (c *Client) loadConfig(v *viper.Viper, prefix string) error {
	setString(v, envKey(prefix, "HOST"), &c.Host)
	setInt(v, envKey(prefix, "PORT"), &c.Port)
	setString(v, envKey(prefix, "SERVER_NAME"), &c.ServerName)
	setDuration(v, envKey(prefix, "TIMEOUT"), &c.Timeout)
	setBool(v, envKey(prefix, "TLS_ENABLED"), &c.TLSEnabled)

	tlsConfig, err := c.buildTLSConfig(v, prefix)
	if err != nil {
		return wrapValidationError("client", err)
	}
	c.TLS = tlsConfig
	return nil
}

func (c *Client) copy() *Client {
	if c == nil {
		return nil
	}
	cp := *c
	return &cp
}

func (c *Client) buildTLSConfig(v *viper.Viper, prefix string) (*tls.Config, error) {
	if !c.TLSEnabled {
		return nil, nil
	}

	tlsConfig := &tls.Config{
		ServerName: c.ServerName,
		MinVersion: tls.VersionTLS12,
	}

	certFile := v.GetString(envKey(prefix, "CERT_FILE"))
	keyFile := v.GetString(envKey(prefix, "KEY_FILE"))
	if certFile != "" && keyFile != "" {
		cert, err := tls.LoadX509KeyPair(certFile, keyFile)
		if err != nil {
			return nil, fmt.Errorf("load key pair: %w", err)
		}
		tlsConfig.Certificates = []tls.Certificate{cert}
	}

	if caFile := v.GetString(envKey(prefix, "CA_FILE")); caFile != "" {
		caCert, err := os.ReadFile(caFile)
		if err != nil {
			return nil, fmt.Errorf("read ca file: %w", err)
		}
		caPool := x509.NewCertPool()
		if !caPool.AppendCertsFromPEM(caCert) {
			return nil, errors.New("failed to append ca certificate")
		}
		tlsConfig.RootCAs = caPool
	}

	return tlsConfig, nil
}
