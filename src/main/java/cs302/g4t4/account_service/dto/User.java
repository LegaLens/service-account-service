package cs302.g4t4.account_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class User {
	@JsonProperty("user_id")
	private Integer userId;
	private String username;
	private String email;
	private String password;

	public User() {}

	public User(Integer userId, String username, String email, String password) {
		this.userId = userId;
		this.username = username;
		this.email = email;
		this.password = password;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}
