package edu.sv.ues.dam235.apirestdemo.dtos;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductsDTO {
    private Integer code;
    private String name;
    private boolean status;
}
