package config

import "github.com/spf13/viper"

type Loader interface {
	loadConfig(v *viper.Viper) error
}
