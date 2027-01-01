package net.mixednutz.app.server.entity;

import java.time.ZonedDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name="LastOnline")
public class Lastonline {

	private Long userId;
	private User user;
	private ZonedDateTime timestamp;
	private String ipAddress;
	
	
	public static Lastonline firstTimeOnline(User user) {
		Lastonline lastonline = new Lastonline(user);
		user.setLastonline(lastonline);
		return lastonline;
	}
	
	public Lastonline() {
		super();
	}

	public Lastonline(User user) {
		this.userId = user.getUserId();
		this.user = user;
	}
	
	@PreUpdate
	@PrePersist
	public void setTimestamp() {
		this.timestamp = ZonedDateTime.now();
	}

	@Id
	@Column(name="user_id", nullable = false, updatable=false, insertable=true)
	public Long getUserId() {
		return userId;
	}
	
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	@OneToOne(mappedBy="lastonline")
	@JoinColumn(name="user_id", updatable=false, insertable=false)
	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public ZonedDateTime getTimestamp() {
		return timestamp;
	}
	public void setTimestamp(ZonedDateTime timestamp) {
		this.timestamp = timestamp;
	}
	@Column(name="ip_address")
	public String getIpAddress() {
		return ipAddress;
	}
	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}
	
}
