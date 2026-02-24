package com.yourname.sharedcontacts.model;

import jakarta.persistence.*;

@Entity
@Table(name="contacts", indexes=@Index(columnList="tenant_id"))
public class Contact {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name="tenant_id", nullable=false)
    private String tenantId;
    
    private String name;
    private String email;
    private String phone;
    private String company;

    @Version
    private Long version; // optimistic locking

    public Contact() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
