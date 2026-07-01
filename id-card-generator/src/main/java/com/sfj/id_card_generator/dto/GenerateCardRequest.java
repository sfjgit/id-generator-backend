package com.sfj.id_card_generator.dto;

import lombok.Data;

@Data
public class GenerateCardRequest {

    private String company;

    private String employeeId;

    private String employeeName;

    private String designation;

    private String bloodGroup;

    private String emergencyName;

    private String emergencyRelation;

    private String emergencyContact;

    private String croppedImage;
}