package com.rutaagro.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tb_client")
public class Client extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 20)
    private String phone;

    // guardado só com os 11 dígitos, sem pontos nem traço
    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    public Client() {}

    public Client(String name, String phone, String cpf) {
        this.name = name;
        this.phone = phone;
        this.cpf = cpf;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
}
