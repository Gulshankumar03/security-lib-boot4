package com.tcs.aadesh.session;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginSessionRepository extends JpaRepository<LoginSession, String> {

	boolean existsByLoginIdAndUserIdAndLoginFlag(String loginId, String userId, String loginFlag);
}