package config

import (
	"errors"
	"net"
	"strconv"
	"time"

	"github.com/spf13/viper"
)

type Server struct {
	Host              string
	Port              int
	ReadTimeout       time.Duration
	ReadHeaderTimeout time.Duration
	WriteTimeout      time.Duration
	IdleTimeout       time.Duration
	ShutdownTimeout   time.Duration
	Enabled           bool
}

func (c *Server) Validate() error {
	if !c.Enabled {
		return nil
	}
	switch {
	case c.Host == "":
		return wrapValidationError("server", errors.New("host cannot be empty"))
	case c.Port < 1 || c.Port > 65535:
		return wrapValidationError("server", errors.New("port cannot be empty"))
	case c.ReadTimeout <= 0:
		return wrapValidationError("server", errors.New("read_timeout cannot be empty"))
	case c.ReadHeaderTimeout <= 0:
		return wrapValidationError("server", errors.New("read_header_timeout must be positive"))
	case c.WriteTimeout <= 0:
		return wrapValidationError("server", errors.New("write_timeout cannot be empty"))
	case c.IdleTimeout <= 0:
		return wrapValidationError("server", errors.New("idle_timeout cannot be empty"))
	case c.ShutdownTimeout <= 0:
		return wrapValidationError("server", errors.New("shutdown_timeout cannot be empty"))
	default:
		return nil
	}
}

func (c *Server) loadConfig(v *viper.Viper) error {
	const p = "SERVER"
	setInt(v, "GATEWAY_PORT", &c.Port)
	setString(v, envKey(p, "HOST"), &c.Host)
	setInt(v, envKey(p, "PORT"), &c.Port)
	setDuration(v, envKey(p, "READ_TIMEOUT"), &c.ReadTimeout)
	setDuration(v, envKey(p, "READ_HEADER_TIMEOUT"), &c.ReadHeaderTimeout)
	setDuration(v, envKey(p, "WRITE_TIMEOUT"), &c.WriteTimeout)
	setDuration(v, envKey(p, "IDLE_TIMEOUT"), &c.IdleTimeout)
	setDuration(v, envKey(p, "SHUTDOWN_TIMEOUT"), &c.ShutdownTimeout)
	setBool(v, envKey(p, "ENABLED"), &c.Enabled)
	return nil
}

func (c *Server) BindAddress() string {
	return net.JoinHostPort(c.Host, strconv.Itoa(c.Port))
}

func (c *Server) copy() *Server {
	cp := *c
	return &cp
}
