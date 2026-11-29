package environment

import (
	"strings"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/types"
)

type ApplicationEnvironment string

const (
	ApplicationEnvironmentUndefined ApplicationEnvironment = "undefined"
	ApplicationEnvironmentDev       ApplicationEnvironment = "dev"
	ApplicationEnvironmentProd      ApplicationEnvironment = "prod"
)

var allowedEnvironments = map[ApplicationEnvironment]struct{}{
	ApplicationEnvironmentDev:  {},
	ApplicationEnvironmentProd: {},
}

func ParseEnvironment(value string) ApplicationEnvironment {
	s := ApplicationEnvironment(strings.ToLower(strings.TrimSpace(value)))
	if !s.IsValid() {
		return ApplicationEnvironmentUndefined
	}
	return s
}

func (t ApplicationEnvironment) String() string { return string(t) }

func (t ApplicationEnvironment) IsValid() bool {
	_, ok := allowedEnvironments[t]
	return ok
}

func (t ApplicationEnvironment) Validate() error {
	if t.IsValid() {
		return nil
	}
	return types.ErrUnsupportedApplicationEnvironment
}

func (t ApplicationEnvironment) IsProd() bool { return t == ApplicationEnvironmentProd }
