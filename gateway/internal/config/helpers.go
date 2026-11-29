package config

import (
	"strings"

	"github.com/spf13/viper"
)

// Значения перезаписываются из env только если переменная задана,
// иначе остаётся дефолт из defaultConfig.

func setString(v *viper.Viper, key string, dst *string) {
	if v.IsSet(key) {
		*dst = v.GetString(key)
	}
}

func setInt(v *viper.Viper, key string, dst *int) {
	if v.IsSet(key) {
		*dst = v.GetInt(key)
	}
}

func setBool(v *viper.Viper, key string, dst *bool) {
	if v.IsSet(key) {
		*dst = v.GetBool(key)
	}
}

func setFloat64(v *viper.Viper, key string, dst *float64) {
	if v.IsSet(key) {
		*dst = v.GetFloat64(key)
	}
}

func setDuration[T ~int64](v *viper.Viper, key string, dst *T) {
	if v.IsSet(key) {
		*dst = T(v.GetDuration(key))
	}
}

func setStringSlice(v *viper.Viper, key string, dst *[]string) {
	if !v.IsSet(key) {
		return
	}
	raw := strings.Split(v.GetString(key), ",")
	out := make([]string, 0, len(raw))
	for _, s := range raw {
		if s = strings.TrimSpace(s); s != "" {
			out = append(out, s)
		}
	}
	*dst = out
}

func envKey(prefix, name string) string {
	prefix = strings.Trim(prefix, "_")
	if prefix == "" {
		return name
	}
	return prefix + "_" + name
}
