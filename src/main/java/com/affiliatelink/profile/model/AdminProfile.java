package com.affiliatelink.profile.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "profile_admin")
@Getter
@Setter
@NoArgsConstructor
public class AdminProfile extends Profile{
}
