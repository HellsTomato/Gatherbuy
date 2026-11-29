package config

import (
	"errors"
	"github.com/spf13/viper"
	"slices"
)

type CORS struct{ AllowedOrigins []string }

func (c *CORS) Validate() error {
	if len(c.AllowedOrigins) == 0 {
		return errors.New("CORS_ALLOWED_ORIGINS cannot be empty")
	}
	return nil
}
func (c *CORS) loadConfig(v *viper.Viper) error {
	setStringSlice(v, "CORS_ALLOWED_ORIGINS", &c.AllowedOrigins)
	return nil
}
func (c *CORS) copy() *CORS { return &CORS{AllowedOrigins: slices.Clone(c.AllowedOrigins)} }
