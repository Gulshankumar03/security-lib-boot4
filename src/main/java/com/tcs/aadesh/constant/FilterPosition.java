package com.tcs.aadesh.constant;

public enum FilterPosition {
	BEFORE_AUTHENTICATION,   // before the JWT is read; no user available yet
	BEFORE_SESSION_CHECK,    // JWT authenticated, login-session check not run yet
	AFTER_SESSION_CHECK      // fully authenticated and session verified
}
