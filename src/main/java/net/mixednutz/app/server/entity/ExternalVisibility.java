package net.mixednutz.app.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;

/**
 * A visibility list (or role) maintained by an external system.
 * 
 * (ie. Patreon tiers)
 * 
 * @author apfesta
 *
 */
@Entity
@Table(name = "x_visibility_list")
public class ExternalVisibility {
	
	private Long id; //unique primary key
	private String providerId; //the provider's ID
	private String providerListId; //The provider's ID for this list.
	private String name; //the name of the list
	private String providerUri; //link for the user to join/subscribe this list
	
	/**
	 * Default Constructor for JPA instantiation
	 */
	public ExternalVisibility() {
		super();
	}

	/**
	 * Constructor for static {@link #of(String, String, String)} instantiation
	 * 
	 * @param providerId
	 * @param providerListId
	 * @param name
	 */
	private ExternalVisibility(String providerId, String providerListId, String name, String providerUri) {
		super();
		this.providerId = providerId;
		this.providerListId = providerListId;
		this.name = name;
		this.providerUri = providerUri;
	}
	
	public static ExternalVisibility of(String providerId, String providerListId, String name, String providerUri) {
		return new ExternalVisibility(providerId, providerListId, name, providerUri);
	}
	
	@Id
	@Column(name = "external_visibility_id")
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "hibernate_sequences")
	@TableGenerator(name = "hibernate_sequences", table = "hibernate_sequences",
		pkColumnName = "sequence_name", valueColumnName = "next_val",
		pkColumnValue = "default", allocationSize = 1)
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	
	public String getProviderId() {
		return providerId;
	}
	public void setProviderId(String providerId) {
		this.providerId = providerId;
	}
	public String getProviderListId() {
		return providerListId;
	}
	public void setProviderListId(String providerListId) {
		this.providerListId = providerListId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getProviderUri() {
		return providerUri;
	}
	public void setProviderUri(String providerUri) {
		this.providerUri = providerUri;
	}
	
}
