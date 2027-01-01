package net.mixednutz.app.server.entity;

import java.time.ZonedDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;
import jakarta.persistence.Transient;

import org.springframework.social.connect.ConnectionData;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonTypeName;

import net.mixednutz.api.provider.IOauth1Credentials;
import net.mixednutz.api.provider.IOauth2Credentials;

public class ExternalCredentials {
	
	@Entity
	@Table(name = "x_credentials")
	@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
	@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
	public static class ExternalAccountCredentials extends AbstractCredentials {

		private Long id;
		private String type;
		private ZonedDateTime dateCreated;
		private ZonedDateTime dateModified;

		private User user;
		
		private VisibilityType visibility;

		public ExternalAccountCredentials() {
			super();
		}

		public ExternalAccountCredentials(String type) {
			this();
			this.type = type;
		}

		@Id
		@Column(name = "cred_id")
		@GeneratedValue(strategy = GenerationType.TABLE, generator = "hibernate_sequences")
		@TableGenerator(name = "hibernate_sequences", table = "hibernate_sequences",
			pkColumnName = "sequence_name", valueColumnName = "next_val",
			pkColumnValue = "default", allocationSize = 1)
		public Long getId() {
			return this.id;
		}

		public void setId(Long id) {
			this.id = id;
		}
		
		@Column(name="type",insertable=false, updatable=false)
		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		@JsonIgnore
		@ManyToOne()
		@JoinColumn(name = "user_id")
		public User getUser() {
			return user;
		}

		@Column
		public ZonedDateTime getDateModified() {
			return this.dateModified;
		}
		
		@Column
		public ZonedDateTime getDateCreated() {
			return dateCreated;
		}

		public void setUser(User user) {
			this.user = user;
		}

		public void setDateModified(ZonedDateTime dateModified) {
			this.dateModified = dateModified;
		}
		public void setDateCreated(ZonedDateTime dateCreated) {
			this.dateCreated = dateCreated;
		}
		
		/**
		 * This is only used for passing newly conencted credentials to a feed.
		 * This flag is not persisted.
		 * 
		 * @return
		 */
		@Transient
		public VisibilityType getVisibility() {
			return visibility;
		}

		public void setVisibility(VisibilityType visibility) {
			this.visibility = visibility;
		}

		@PrePersist
		void createdAt() {
			setDateCreated(ZonedDateTime.now());
			setDateModified(getDateCreated());
		}

		@PreUpdate
		void updatedAt() {
			setDateModified(ZonedDateTime.now());
		}

	}
	
	@Entity
	@Table(name = "x_credentials_oauth1")
	@JsonTypeName(Oauth1Credentials.OAUTH1)
	public static class Oauth1Credentials extends ExternalAccountCredentials 
		implements IOauth1Credentials {
		
		public static final String OAUTH1 = "oauth1";
		
		private String accessToken;
		private String secret;
		
		public Oauth1Credentials() {
			super(OAUTH1);
		}

		public String getAccessToken() {
			return accessToken;
		}
		public void setAccessToken(String accessToken) {
			this.accessToken = accessToken;
		}
		public String getSecret() {
			return secret;
		}
		public void setSecret(String secret) {
			this.secret = secret;
		}
		
	}
	
	@Entity
	@Table(name = "x_credentials_oauth2")
	@JsonTypeName(Oauth2Credentials.OAUTH2)
	public static class Oauth2Credentials extends ExternalAccountCredentials 
		implements IOauth2Credentials {
			
		public static final String OAUTH2 = "oauth2";
		static final int TOKEN_LENGTH = 2048;
		
		private String authCode;
		private String refreshToken;
		private Long expireTime;
		
		
		public Oauth2Credentials() {
			super(OAUTH2);
		}

		/*
		 * Tokens can be long: Bluesky's are JWTs of ~400+ characters. Existing
		 * databases need a manual ALTER (ddl-auto update doesn't widen columns).
		 */
		@Column(name = "auth_code", length = TOKEN_LENGTH)
		public String getAuthCode() {
			return authCode;
		}
		public void setAuthCode(String authCode) {
			this.authCode = authCode;
		}
		@JsonIgnore
		@Column(name = "refresh_token", length = TOKEN_LENGTH)
		public String getRefreshToken() {
			return refreshToken;
		}
		public void setRefreshToken(String refreshToken) {
			this.refreshToken = refreshToken;
		}
		public Long getExpireTime() {
			return expireTime;
		}
		public void setExpireTime(Long expireTime) {
			this.expireTime = expireTime;
		}
		
		public ConnectionData createConnectionData() {
			return new ConnectionData(getProviderId(), null, null, null, null, 
					getAuthCode(), null, getRefreshToken(), 
					getExpireTime());
		}
		
	}
	
}
