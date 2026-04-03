package com.tms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CarrierCreateDTO {

    @NotBlank(message = "承运商名称不能为空")
    @Size(max = 100, message = "承运商名称不能超过100字符")
    private String name;

    @Size(max = 50, message = "联系人姓名不能超过50字符")
    private String contactName;

    @Size(max = 20, message = "联系电话不能超过20字符")
    private String contactPhone;

    @Size(max = 255, message = "地址不能超过255字符")
    private String address;

    @Size(max = 50, message = "资质证照号不能超过50字符")
    private String licenseNo;

    private String status = "ACTIVE";
}
