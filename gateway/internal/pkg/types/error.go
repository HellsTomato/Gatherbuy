package types

import "errors"

var (
	ErrUnsupportedRole                   = errors.New("unsupported role")
	ErrUnsupportedAccessLevel            = errors.New("unsupported access level")
	ErrUnsupportedApplicationEnvironment = errors.New("unsupported application environment")
)
