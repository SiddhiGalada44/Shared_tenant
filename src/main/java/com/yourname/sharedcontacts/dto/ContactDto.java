package com.yourname.sharedcontacts.dto;

public class ContactDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String company;
    private Long version;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
