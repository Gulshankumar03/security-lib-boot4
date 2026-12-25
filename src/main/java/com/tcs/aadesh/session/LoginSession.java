package com.tcs.aadesh.session;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "USER_LOGIN_SESSION")
public class LoginSession {

	@Id
	@Column(name = "LOGIN_ID", length = 100, nullable = false)
	private String loginId;

	@Column(name = "USER_ID", length = 100, nullable = false)
	private String userId;

	@Column(name = "LOGIN_FLAG", columnDefinition = "CHAR(1)", nullable = false)
	private String loginFlag;

	@Column(name = "LOGIN_TIME", nullable = false)
	private LocalDateTime loginTime;

	@Column(name = "LOGOUT_TIME")
	private LocalDateTime logoutTime;

	public LoginSession() {
		super();
		// TODO Auto-generated constructor stub
	}

	public LoginSession(String loginId, String userId, String loginFlag, LocalDateTime loginTime,
			LocalDateTime logoutTime) {
		super();
		this.loginId = loginId;
		this.userId = userId;
		this.loginFlag = loginFlag;
		this.loginTime = loginTime;
		this.logoutTime = logoutTime;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getLoginFlag() {
		return loginFlag;
	}

	public void setLoginFlag(String loginFlag) {
		this.loginFlag = loginFlag;
	}

	public LocalDateTime getLoginTime() {
		return loginTime;
	}

	public void setLoginTime(LocalDateTime loginTime) {
		this.loginTime = loginTime;
	}

	public LocalDateTime getLogoutTime() {
		return logoutTime;
	}

	public void setLogoutTime(LocalDateTime logoutTime) {
		this.logoutTime = logoutTime;
	}

	@Override
	public String toString() {
		return "LoginSession [loginId=" + loginId + ", userId=" + userId + ", loginFlag=" + loginFlag + ", loginTime="
				+ loginTime + ", logoutTime=" + logoutTime + "]";
	}

}