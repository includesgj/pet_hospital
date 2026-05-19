package com.example.sgj.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/*
 * DTO (Data Transfer Object)
 *   用于接收前端请求参数,与 Entity 分离
 *   好处: 不暴露数据库字段,校验规则清晰
 *
 * 校验注解 (Jakarta Bean Validation / JSR-380):
 *
 * @NotNull
 *   值不能为 null
 *   适用: 任何类型 (Long, String, BigDecimal 等)
 *   注意: String 为 "" 不算 null,会通过 @NotNull 校验
 *
 * @NotBlank
 *   值不能为 null 且 trim 后长度 > 0
 *   适用: String 类型
 *   区别: @NotNull("")=通过, @NotEmpty(" ")=通过, @NotBlank(" ")=不通过
 *
 * @DecimalMin
 *   值必须 >= 指定值
 *   属性: value = 最小值, inclusive = 是否包含等号 (默认 true)
 *   类似注解: @DecimalMax, @Min(整数), @Max(整数)
 *
 * 其他常用校验注解:
 *   @NotEmpty: 集合/字符串不能为 null 且不为空
 *   @Size(min=2, max=20): 字符串长度/集合大小范围
 *   @Email: 邮箱格式
 *   @Pattern(regexp="..."): 正则匹配
 *   @Positive / @Negative: 正数/负数
 *   @Past / @Future: 过去/未来日期
 *   @Range(min=1, max=100): 数值范围
 *
 * 触发校验: Controller 方法参数前加 @Valid 或 @Validated
 * 校验失败: 抛出 MethodArgumentNotValidException
 */

public class OrderRequest {

    // message 属性: 校验失败时返回的错误信息

    @NotNull(message = "userId cannot be null")
    private Long userId;

    @NotBlank(message = "product cannot be blank")
    private String product;

    @NotNull(message = "amount cannot be null")
    @DecimalMin(value = "0.01", message = "amount must be > 0")
    private BigDecimal amount;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
