package br.com.mge.model;import jakarta.persistence.*;import lombok.*;
@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder public class AppSetting{@Id private String settingKey;@Column(length=500)private String settingValue;}
