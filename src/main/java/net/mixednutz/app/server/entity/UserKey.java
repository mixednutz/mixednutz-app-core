package net.mixednutz.app.server.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;

import org.hibernate.Length;

@Entity
public class UserKey {

	private Long userId;
	private User user;
	
	private byte[] privateKey;
	private byte[] publicKey;
	
	@Id
	@Column(name="user_id", nullable = false, updatable=false)
	public Long getUserId() {
		return userId;
	}

	@OneToOne(fetch=FetchType.LAZY, cascade = CascadeType.MERGE)
	@PrimaryKeyJoinColumn(name="user_id")
	public User getUser() {
		return user;
	}
	
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	
	public void setUser(User user) {
		this.user = user;
	}
	@Lob
	@Column(name="private_key", length=Length.LONG32)
	public byte[] getPrivateKey() {
		return privateKey;
	}
	public void setPrivateKey(byte[] privateKey) {
		this.privateKey = privateKey;
	}
	@Lob
	@Column(name="public_key", length=Length.LONG32)
	public byte[] getPublicKey() {
		return publicKey;
	}
	public void setPublicKey(byte[] publicKey) {
		this.publicKey = publicKey;
	}
	
	
	
}
