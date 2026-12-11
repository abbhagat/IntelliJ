package com.app.redis.model;

import jakarta.persistence.*;
import lombok.Getter;
import java.io.Serial;
import java.io.Serializable;

@Entity
@Getter
@Table(name = "LOCATION")
public class Location implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "LOC_ID")
  private Long locId;

  @Column(name = "CITY", nullable = false, length = 100)
  private String city;

  @Column(name = "COUNTRY_CODE", nullable = false, length = 100)
  private String countryCode;

  protected Location() {}

  public Location(String city, String countryCode) {
    this.city = city;
    this.countryCode = countryCode;
  }

  public void update(String city, String countryCode) {
    this.city = city;
    this.countryCode = countryCode;
  }

}
