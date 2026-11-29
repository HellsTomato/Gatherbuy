package config

import "fmt"

func wrapValidationError(name string, err error) error {
	if err == nil {
		return nil
	}

	return fmt.Errorf("%s validation error: %w", name, err)
}
