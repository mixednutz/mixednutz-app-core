package net.mixednutz.app.server.entity;

import static net.mixednutz.app.server.entity.ExternalCredentials.Oauth1Credentials.OAUTH1;
import static net.mixednutz.app.server.entity.ExternalCredentials.Oauth2Credentials.OAUTH2;

import java.time.ZonedDateTime;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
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

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.annotation.JsonIgnore;

import net.mixednutz.api.core.model.Image;
import net.mixednutz.api.provider.ICredentials;
import net.mixednutz.app.server.entity.ExternalCredentials.Oauth1Credentials;
import net.mixednutz.app.server.entity.ExternalCredentials.Oauth2Credentials;

public class ExternalFeeds {
	
	@Entity
	@Table(name = "x_feed")
	@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
	@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
	public static abstract class AbstractFeed {

		private Long feedId;
		private String providerId;
		private User user; //foreign key
		private String username; //feed's username
		private String name;
		private String imageUrl;
		private String type;
		private ZonedDateTime dateCreated;
		private ZonedDateTime dateModified;
		private ZonedDateTime lastCrawled;
		private String lastCrawledHomeTimelineKey; //used for seek pagination
		private String lastCrawledUserTimelineKey; //used for seek pagination
		private VisibilityType visibility = VisibilityType.PRIVATE; //Default to private
		private Map<String, Object> referenceData;

		public AbstractFeed() {
			super();
		}

		public AbstractFeed(String type) {
			this();
			this.type = type;
		}
		
		@Id
		@Column(name = "feed_id")
		@GeneratedValue(strategy = GenerationType.TABLE, generator = "hibernate_sequences")
		@TableGenerator(name = "hibernate_sequences", table = "hibernate_sequences",
			pkColumnName = "sequence_name", valueColumnName = "next_val",
			pkColumnValue = "default", allocationSize = 1)
		public Long getFeedId() {
			return feedId;
		}

		public void setFeedId(Long feedId) {
			this.feedId = feedId;
		}

		@Column(name="type",insertable=false, updatable=false)
		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		@Column(name="provider_id",nullable=false)
		public String getProviderId() {
			return providerId;
		}

		public void setProviderId(String providerId) {
			this.providerId = providerId;
		}

		@Column(name="name")
		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		@Column(name="image_url")
		@JsonIgnore
		public String getImageUrl() {
			return imageUrl;
		}

		public void setImageUrl(String imageUrl) {
			this.imageUrl = imageUrl;
		}
		
		@Transient
		public Image getImage() {
			return new Image(this.imageUrl);
		}

		/**
		 * Foreign relationship back to the User entity
		 * @return
		 */
		@ManyToOne()
		@JoinColumn(name="user_id")
		@JsonIgnore
		public User getUser() {
			return user;
		}
				
		public void setUser(User user) {
			this.user = user;
		}

		/**
		 * Feed's username
		 * @return
		 */
		public String getUsername() {
			return username;
		}

		public void setUsername(String providerUsername) {
			this.username = providerUsername;
		}

		public ZonedDateTime getDateCreated() {
			return dateCreated;
		}

		public void setDateCreated(ZonedDateTime dateCreated) {
			this.dateCreated = dateCreated;
		}

		public ZonedDateTime getDateModified() {
			return dateModified;
		}

		public void setDateModified(ZonedDateTime dateUpdated) {
			this.dateModified = dateUpdated;
		}

		public ZonedDateTime getLastCrawled() {
			return lastCrawled;
		}

		public void setLastCrawled(ZonedDateTime lastCrawled) {
			this.lastCrawled = lastCrawled;
		}

		public String getLastCrawledHomeTimelineKey() {
			return lastCrawledHomeTimelineKey;
		}

		public void setLastCrawledHomeTimelineKey(String lastCrawledKey) {
			this.lastCrawledHomeTimelineKey = lastCrawledKey;
		}

		public String getLastCrawledUserTimelineKey() {
			return lastCrawledUserTimelineKey;
		}

		public void setLastCrawledUserTimelineKey(String lastCrawledUserTimelineKey) {
			this.lastCrawledUserTimelineKey = lastCrawledUserTimelineKey;
		}

		/**
		 * Visibility allows others to view your external posts. 
		 * If the external service considers your feed private or protected
		 * this flag will automatically be set to Visibility.PRIVATE.
		 * 
		 * PRIVATE feeds will also never be polled.
		 * @return
		 */
		@Enumerated
		@JdbcTypeCode(SqlTypes.INTEGER)
		public VisibilityType getVisibility() {
			return visibility;
		}

		public void setVisibility(VisibilityType visibility) {
			this.visibility = visibility;
		}

		@Transient
		public Map<String, Object> getReferenceData() {
			return referenceData;
		}

		public void setReferenceData(Map<String, Object> referenceData) {
			this.referenceData = referenceData;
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

		@Override
		public int hashCode() {
			return (feedId+"|"+providerId).hashCode();
		}

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof AbstractFeed) {
				return providerId.equals(((AbstractFeed) obj).providerId) &&
						feedId.equals(((AbstractFeed) obj).feedId);
			}
			return super.equals(obj);
		}
		 			
	}
	
	public static abstract class AbstractAuthenticatedFeed<C extends ICredentials> extends AbstractFeed {
		
		protected C credentials;

		public AbstractAuthenticatedFeed(String type) {
			super(type);
		}

		public abstract C getCredentials();

		public void setCredentials(C credentials) {
			this.credentials = credentials;
		}

	}
	
	@Entity
	@DiscriminatorValue(OAUTH1)
	public static class Oauth1AuthenticatedFeed extends AbstractAuthenticatedFeed<Oauth1Credentials> {

		public Oauth1AuthenticatedFeed() {
			super(OAUTH1);
		}
		
		@ManyToOne
		@JoinColumn(name = "cred_oauth1_id")
		@JsonIgnore
		public Oauth1Credentials getCredentials() {
			return credentials;
		}
				
	}
	
	@Entity
	@DiscriminatorValue(OAUTH2)
	public static class Oauth2AuthenticatedFeed extends AbstractAuthenticatedFeed<Oauth2Credentials> {

		public Oauth2AuthenticatedFeed() {
			super(OAUTH2);
		}
		
		@ManyToOne
		@JoinColumn(name = "cred_oauth2_id")
		@JsonIgnore
		public Oauth2Credentials getCredentials() {
			return credentials;
		}
				
	}

}
