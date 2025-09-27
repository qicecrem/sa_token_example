package com.example.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import java.io.Serializable;

/**
 * 统一返回结果类（泛型支持）
 * <p>用于规范所有接口的响应格式，解决接口返回结构不一致问题，支持动态设置响应数据、状态码和消息</p>
 * <p>特性：1. 内置HTTP标准状态码与自定义业务状态码映射；2. 支持链式调用；3. 可转换为Spring ResponseEntity确保HTTP状态码对齐；4. 自动生成响应时间戳</p>
 *
 * @param <T> 响应数据的泛型类型（支持任意数据结构：单个对象、集合、基本类型等）
 * @author （可补充作者）
 * @since （可补充版本/创建时间）
 */
@Data
public class Result<T> implements Serializable {
    /**
     * 序列化版本号
     * <p>用于Java对象序列化/反序列化时的版本一致性校验，防止类结构变更导致反序列化失败</p>
     */
    private static final long serialVersionUID = 1L;

    /**
     * 响应状态码
     * <p>取值说明：1. HTTP标准状态码（200=成功、400=参数错误、401=未授权等）；2. 自定义业务状态码（1000+，如1001=参数验证失败）</p>
     */
    @Schema(description = "状态码（HTTP标准码或自定义业务码）")
    private Integer code;

    /**
     * 响应消息
     * <p>用于向客户端返回可读的操作结果描述（如“操作成功”“参数格式错误”），支持自定义提示文本</p>
     */
    @Schema(description = "响应消息（操作结果描述）")
    private String message;

    /**
     * 响应数据
     * <p>接口返回的业务数据（如用户列表、详情信息等），泛型支持任意类型，无数据时为null</p>
     */
    @Schema(description= "响应数据（业务数据内容，无数据时为null）")
    private T data;

    /**
     * 响应时间戳
     * <p>接口响应的时间戳（毫秒级），自动填充当前系统时间，无需手动设置，用于客户端时间校验或日志追溯</p>
     */
    @Schema(description = "响应时间戳（毫秒级，自动生成）")
    private long timestamp;

    /**
     * 无参构造方法
     * <p>自动初始化响应时间戳（当前系统时间），避免手动设置的繁琐性</p>
     */
    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 状态码常量池（内部静态类）
     * <p>集中管理所有状态码，避免硬编码，便于维护和统一修改</p>
     * <p>分类：1. HTTP标准状态码；2. 自定义业务状态码（1000+，可根据业务扩展）</p>
     */
    public static final class Code {
        /**
         * 私有构造方法
         * <p>防止外部实例化该常量类（仅作为常量容器使用）</p>
         */
        private Code() {}

        // ====================== HTTP标准成功状态码 ======================
        /** 成功（HTTP 200）- 通用操作成功 */
        public static final Integer SUCCESS = 200;
        /** 创建成功（HTTP 201）- 资源创建操作成功（如新增用户、新增订单） */
        public static final Integer CREATED = 201;
        /** 接受请求（HTTP 202）- 请求已接受但尚未处理完成（如异步任务提交） */
        public static final Integer ACCEPTED = 202;

        // ====================== HTTP标准客户端错误码 ======================
        /**  bad请求（HTTP 400）- 请求参数错误、格式非法等客户端请求问题 */
        public static final Integer BAD_REQUEST = 400;
        /** 未授权（HTTP 401）- 身份未验证（如未登录、token过期、token无效） */
        public static final Integer UNAUTHORIZED = 401;
        /** 禁止访问（HTTP 403）- 身份已验证但无权限操作（如普通用户访问管理员接口） */
        public static final Integer FORBIDDEN = 403;
        /** 资源不存在（HTTP 404）- 请求的资源不存在（如查询不存在的用户ID、接口路径错误） */
        public static final Integer NOT_FOUND = 404;
        /** 方法不允许（HTTP 405）- 请求方式与接口支持的方式不匹配（如GET请求调用POST接口） */
        public static final Integer METHOD_NOT_ALLOWED = 405;

        // ====================== HTTP标准服务器错误码 ======================
        /** 服务器内部错误（HTTP 500）- 服务器逻辑异常、代码错误等服务端问题 */
        public static final Integer INTERNAL_SERVER_ERROR = 500;
        /** 服务不可用（HTTP 503）- 服务器暂时无法提供服务（如服务降级、维护中） */
        public static final Integer SERVICE_UNAVAILABLE = 503;

        // ====================== 自定义业务状态码（1000+ 避免与HTTP码冲突） ======================
        /** 业务逻辑错误 - 通用业务异常（如“余额不足”“订单状态异常”） */
        public static final Integer BUSINESS_ERROR = 1000;
        /** 数据验证错误 - 参数校验失败（如“手机号格式错误”“密码长度不足”） */
        public static final Integer VALIDATION_ERROR = 1001;
        /** 数据不存在 - 业务数据未找到（如“用户不存在”“商品已下架”） */
        public static final Integer DATA_NOT_EXIST = 1002;
        /** 数据已存在 - 重复创建数据（如“手机号已注册”“订单号已存在”） */
        public static final Integer DATA_ALREADY_EXIST = 1003;
    }

    /**
     * 消息常量池（内部静态类）
     * <p>集中管理所有默认响应消息，避免硬编码，确保消息文本统一（如“操作成功”而非“成功”“ok”）</p>
     */
    public static final class Message {
        /**
         * 私有构造方法
         * <p>防止外部实例化该常量类（仅作为常量容器使用）</p>
         */
        private Message() {}

        // ====================== 成功类消息 ======================
        /** 通用成功消息 */
        public static final String SUCCESS = "操作成功";
        /** 通用失败消息 */
        public static final String FAIL = "操作失败";
        /** 资源创建成功消息（对应Code.CREATED） */
        public static final String CREATED = "创建成功";
        /** 资源更新成功消息 */
        public static final String UPDATED = "更新成功";
        /** 资源删除成功消息 */
        public static final String DELETED = "删除成功";

        // ====================== 客户端错误类消息 ======================
        /** 参数错误消息（对应Code.BAD_REQUEST） */
        public static final String BAD_REQUEST = "请求参数错误";
        /** 未授权消息（对应Code.UNAUTHORIZED） */
        public static final String UNAUTHORIZED = "未授权访问";
        /** 禁止访问消息（对应Code.FORBIDDEN） */
        public static final String FORBIDDEN = "禁止访问";
        /** 资源不存在消息（对应Code.NOT_FOUND） */
        public static final String NOT_FOUND = "资源不存在";

        // ====================== 服务器/业务错误类消息 ======================
        /** 服务器内部错误消息（对应Code.INTERNAL_SERVER_ERROR） */
        public static final String INTERNAL_SERVER_ERROR = "服务器内部错误";
        /** 通用业务错误消息（对应Code.BUSINESS_ERROR） */
        public static final String BUSINESS_ERROR = "业务处理异常";
        /** 数据验证错误消息（对应Code.VALIDATION_ERROR） */
        public static final String VALIDATION_ERROR = "数据验证失败";
    }

    /**
     * 核心构建方法
     * <p>统一初始化Result对象的核心属性，所有静态工厂方法（如ok、fail）均基于此方法实现</p>
     *
     * @param data    响应数据（泛型T，无数据时传null）
     * @param code    响应状态码（参考Code常量类）
     * @param message 响应消息（参考Message常量类或自定义文本）
     * @param <T>     响应数据的泛型类型
     * @return 构建完成的Result<T>对象
     */
    public static <T> Result<T> build(T data, Integer code, String message) {
        Result<T> result = new Result<>();
        result.setData(data);
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    // ====================== 成功场景静态工厂方法 ======================

    /**
     * 通用成功响应（无数据）
     * <p>适用场景：无需返回业务数据的成功操作（如删除、登出）</p>
     * <p>默认状态码：Code.SUCCESS(200)，默认消息：Message.SUCCESS("操作成功")</p>
     *
     * @param <T> 泛型占位符（无数据时可忽略，如Result.ok()）
     * @return 成功响应Result对象
     */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /**
     * 通用成功响应（带数据）
     * <p>适用场景：需要返回业务数据的成功操作（如查询列表、查询详情）</p>
     * <p>默认状态码：Code.SUCCESS(200)，默认消息：Message.SUCCESS("操作成功")</p>
     *
     * @param data 响应业务数据（如List<User>、User对象）
     * @param <T>  响应数据的泛型类型
     * @return 带数据的成功响应Result对象
     */
    public static <T> Result<T> ok(T data) {
        return build(data, Code.SUCCESS, Message.SUCCESS);
    }

    /**
     * 通用成功响应（带数据+自定义消息）
     * <p>适用场景：需要自定义成功提示的操作（如“订单提交成功”而非默认“操作成功”）</p>
     * <p>默认状态码：Code.SUCCESS(200)</p>
     *
     * @param data    响应业务数据
     * @param message 自定义成功消息（如“订单提交成功”）
     * @param <T>     响应数据的泛型类型
     * @return 带自定义消息的成功响应Result对象
     */
    public static <T> Result<T> ok(T data, String message) {
        return build(data, Code.SUCCESS, message);
    }

    /**
     * 资源创建成功响应（带数据）
     * <p>适用场景：资源创建操作（如新增用户、新增商品）</p>
     * <p>默认状态码：Code.CREATED(201)，默认消息：Message.CREATED("创建成功")</p>
     *
     * @param data 新创建的资源数据（如新增的User对象，含ID）
     * @param <T>  响应数据的泛型类型
     * @return 资源创建成功的Result对象
     */
    public static <T> Result<T> created(T data) {
        return build(data, Code.CREATED, Message.CREATED);
    }

    /**
     * 资源更新成功响应（带数据）
     * <p>适用场景：资源更新操作（如修改用户信息、更新商品价格）</p>
     * <p>默认状态码：Code.SUCCESS(200)，默认消息：Message.UPDATED("更新成功")</p>
     *
     * @param data 更新后的资源数据（如更新后的User对象）
     * @param <T>  响应数据的泛型类型
     * @return 资源更新成功的Result对象
     */
    public static <T> Result<T> updated(T data) {
        return build(data, Code.SUCCESS, Message.UPDATED);
    }

    /**
     * 资源删除成功响应（无数据）
     * <p>适用场景：资源删除操作（如删除用户、删除订单）</p>
     * <p>默认状态码：Code.SUCCESS(200)，默认消息：Message.DELETED("删除成功")</p>
     *
     * @param <T> 泛型占位符
     * @return 资源删除成功的Result对象
     */
    public static <T> Result<T> deleted() {
        return build(null, Code.SUCCESS, Message.DELETED);
    }

    // ====================== 失败场景静态工厂方法 ======================

    /**
     * 通用失败响应（无数据+默认消息）
     * <p>适用场景：无需明确失败原因的通用失败操作</p>
     * <p>默认状态码：Code.INTERNAL_SERVER_ERROR(500)，默认消息：Message.FAIL("操作失败")</p>
     *
     * @param <T> 泛型占位符
     * @return 通用失败响应Result对象
     */
    public static <T> Result<T> fail() {
        return fail(Message.FAIL);
    }

    /**
     * 通用失败响应（无数据+自定义消息）
     * <p>适用场景：需要说明失败原因的通用失败操作（如“网络超时”“数据库连接失败”）</p>
     * <p>默认状态码：Code.INTERNAL_SERVER_ERROR(500)</p>
     *
     * @param message 自定义失败消息（如“网络超时，请重试”）
     * @param <T>     泛型占位符
     * @return 带自定义消息的通用失败响应Result对象
     */
    public static <T> Result<T> fail(String message) {
        return build(null, Code.INTERNAL_SERVER_ERROR, message);
    }

    /**
     * 自定义失败响应（无数据+自定义状态码+自定义消息）
     * <p>适用场景：需要灵活指定状态码和消息的失败操作（如非标准错误场景）</p>
     *
     * @param code    自定义状态码（参考Code常量类或扩展码）
     * @param message 自定义失败消息
     * @param <T>     泛型占位符
     * @return 完全自定义的失败响应Result对象
     */
    public static <T> Result<T> fail(Integer code, String message) {
        return build(null, code, message);
    }

    /**
     * 业务逻辑错误响应（无数据）
     * <p>适用场景：业务规则校验失败（如“余额不足”“订单已支付”“库存不足”）</p>
     * <p>默认状态码：Code.BUSINESS_ERROR(1000)，默认消息：Message.BUSINESS_ERROR("业务处理异常")</p>
     *
     * @param message 自定义业务错误消息（如“余额不足，无法支付”）
     * @param <T>     泛型占位符
     * @return 业务错误响应Result对象
     */
    public static <T> Result<T> businessError(String message) {
        return build(null, Code.BUSINESS_ERROR,
                message != null ? message : Message.BUSINESS_ERROR);
    }

    /**
     * 数据验证错误响应（无数据）
     * <p>适用场景：参数校验失败（如“手机号格式错误”“密码必须包含字母和数字”“必填项为空”）</p>
     * <p>默认状态码：Code.VALIDATION_ERROR(1001)，默认消息：Message.VALIDATION_ERROR("数据验证失败")</p>
     *
     * @param message 自定义验证错误消息（如“手机号格式错误，请重新输入”）
     * @param <T>     泛型占位符
     * @return 数据验证错误响应Result对象
     */
    public static <T> Result<T> validationError(String message) {
        return build(null, Code.VALIDATION_ERROR,
                message != null ? message : Message.VALIDATION_ERROR);
    }

    // ====================== HTTP标准错误场景静态工厂方法 ======================

    /**
     * 400 Bad Request响应（无数据+默认消息）
     * <p>适用场景：客户端请求参数错误（如参数类型不匹配、参数缺失、格式非法）</p>
     * <p>默认状态码：Code.BAD_REQUEST(400)，默认消息：Message.BAD_REQUEST("请求参数错误")</p>
     *
     * @param <T> 泛型占位符
     * @return 400错误响应Result对象
     */
    public static <T> Result<T> badRequest() {
        return build(null, Code.BAD_REQUEST, Message.BAD_REQUEST);
    }

    /**
     * 400 Bad Request响应（无数据+自定义消息）
     * <p>适用场景：需要详细说明参数错误的场景（如“用户姓名不能为空”“年龄必须为正整数”）</p>
     * <p>默认状态码：Code.BAD_REQUEST(400)</p>
     *
     * @param message 自定义参数错误消息（如“用户姓名不能为空，请补充”）
     * @param <T>     泛型占位符
     * @return 带自定义消息的400错误响应Result对象
     */
    public static <T> Result<T> badRequest(String message) {
        return build(null, Code.BAD_REQUEST, message);
    }

    /**
     * 401 Unauthorized响应（无数据+默认消息）
     * <p>适用场景：客户端身份未验证（如未登录、登录过期、token无效/过期、token缺失）</p>
     * <p>默认状态码：Code.UNAUTHORIZED(401)，默认消息：Message.UNAUTHORIZED("未授权访问")</p>
     *
     * @param <T> 泛型占位符
     * @return 401错误响应Result对象
     */
    public static <T> Result<T> unauthorized() {
        return build(null, Code.UNAUTHORIZED, Message.UNAUTHORIZED);
    }

    /**
     * 401 Unauthorized响应（无数据+自定义消息）
     * <p>适用场景：需要明确身份验证失败原因（如“token已过期，请重新登录”“token格式错误”）</p>
     * <p>默认状态码：Code.UNAUTHORIZED(401)</p>
     *
     * @param message 自定义未授权消息（如“token已过期，请重新登录”）
     * @param <T>     泛型占位符
     * @return 带自定义消息的401错误响应Result对象
     */
    public static <T> Result<T> unauthorized(String message) {
        return build(null, Code.UNAUTHORIZED, message);
    }

    /**
     * 403 Forbidden响应（无数据+默认消息）
     * <p>适用场景：客户端身份已验证但无权限操作（如普通用户访问管理员接口、低权限用户修改高权限数据）</p>
     * <p>默认状态码：Code.FORBIDDEN(403)，默认消息：Message.FORBIDDEN("禁止访问")</p>
     *
     * @param <T> 泛型占位符
     * @return 403错误响应Result对象
     */
    public static <T> Result<T> forbidden() {
        return build(null, Code.FORBIDDEN, Message.FORBIDDEN);
    }

    /**
     * 403 Forbidden响应（无数据+自定义消息）
     * <p>适用场景：需要说明权限不足的具体原因（如“您无权限修改其他用户信息”）</p>
     * <p>默认状态码：Code.FORBIDDEN(403)</p>
     *
     * @param message 自定义权限不足消息（如“您无权限操作该订单”）
     * @param <T>     泛型占位符
     * @return 带自定义消息的403错误响应Result对象
     */
    public static <T> Result<T> forbidden(String message) {
        return build(null, Code.FORBIDDEN, message);
    }

    /**
     * 404 Not Found响应（无数据+默认消息）
     * <p>适用场景：请求的资源不存在（如查询不存在的用户ID、访问不存在的接口路径）</p>
     * <p>默认状态码：Code.NOT_FOUND(404)，默认消息：Message.NOT_FOUND("资源不存在")</p>
     *
     * @param <T> 泛型占位符
     * @return 404错误响应Result对象
     */
    public static <T> Result<T> notFound() {
        return build(null, Code.NOT_FOUND, Message.NOT_FOUND);
    }

    /**
     * 404 Not Found响应（无数据+自定义消息）
     * <p>适用场景：需要说明资源不存在的具体原因（如“用户ID=123的用户不存在”）</p>
     * <p>默认状态码：Code.NOT_FOUND(404)</p>
     *
     * @param message 自定义资源不存在消息（如“用户ID=123不存在，请核对”）
     * @param <T>     泛型占位符
     * @return 带自定义消息的404错误响应Result对象
     */
    public static <T> Result<T> notFound(String message) {
        return build(null, Code.NOT_FOUND, message);
    }

    /**
     * 500 Internal Server Error响应（无数据+默认消息）
     * <p>适用场景：服务器内部逻辑错误（如代码bug、数据库异常、第三方服务调用失败）</p>
     * <p>默认状态码：Code.INTERNAL_SERVER_ERROR(500)，默认消息：Message.INTERNAL_SERVER_ERROR("服务器内部错误")</p>
     *
     * @param <T> 泛型占位符
     * @return 500错误响应Result对象
     */
    public static <T> Result<T> error() {
        return build(null, Code.INTERNAL_SERVER_ERROR, Message.INTERNAL_SERVER_ERROR);
    }

    /**
     * 500 Internal Server Error响应（无数据+自定义消息）
     * <p>适用场景：需要说明服务器错误的具体场景（如“数据库连接超时，请稍后重试”）</p>
     * <p>默认状态码：Code.INTERNAL_SERVER_ERROR(500)</p>
     *
     * @param message 自定义服务器错误消息（如“数据库连接超时，请稍后重试”）
     * @param <T>     泛型占位符
     * @return 带自定义消息的500错误响应Result对象
     */
    public static <T> Result<T> error(String message) {
        return build(null, Code.INTERNAL_SERVER_ERROR, message);
    }

    // ====================== 链式调用方法（动态修改属性） ======================

    /**
     * 链式设置响应数据
     * <p>适用场景：通过静态工厂方法创建Result后，需动态补充数据（如Result.ok().data(userList)）</p>
     *
     * @param data 响应业务数据
     * @return 当前Result<T>对象（支持链式调用，如Result.ok().data(list).message("查询成功")）
     */
    public Result<T> data(T data) {
        this.setData(data);
        return this;
    }

    /**
     * 链式设置响应消息
     * <p>适用场景：通过静态工厂方法创建Result后，需动态修改消息（如Result.ok().message("用户列表查询成功")）</p>
     *
     * @param message 响应消息
     * @return 当前Result<T>对象（支持链式调用）
     */
    public Result<T> message(String message) {
        this.setMessage(message);
        return this;
    }

    /**
     * 链式设置响应状态码
     * <p>适用场景：通过静态工厂方法创建Result后，需动态修改状态码（如Result.ok().code(202).message("请求已接受")）</p>
     *
     * @param code 响应状态码
     * @return 当前Result<T>对象（支持链式调用）
     */
    public Result<T> code(Integer code) {
        this.setCode(code);
        return this;
    }

    /**
     * 转换为Spring ResponseEntity对象
     * <p>核心作用：确保HTTP响应的状态码（Response Status）与Result的code字段一致，解决“业务码与HTTP码不一致”问题</p>
     * <p>场景说明：若直接返回Result，Spring默认HTTP状态码为200；通过此方法转换后，HTTP状态码会跟随code字段（如code=401时，HTTP状态码也为401）</p>
     *
     * @return Spring ResponseEntity<Result<T>> 对象（可直接作为Controller方法返回值）
     */
    public ResponseEntity<Result<T>> toResponseEntity() {
        return ResponseEntity.status(this.getCode()).body(this);
    }

    /**
     * 判断响应是否为成功状态
     * <p>判断规则：状态码在[200, 300)区间内（符合HTTP成功状态码规范）</p>
     * <p>适用场景：拦截器、过滤器或前端代码中快速判断操作是否成功（如if(result.isSuccess()) { ... }）</p>
     *
     * @return true=成功，false=失败
     */
    public boolean isSuccess() {
        return this.code != null && this.code >= 200 && this.code < 300;
    }

    /**
     * 判断响应是否为客户端错误状态
     * <p>判断规则：状态码在[400, 500)区间内（符合HTTP客户端错误码规范）</p>
     * <p>适用场景：快速定位错误类型（如客户端参数错误、未授权等）</p>
     *
     * @return true=客户端错误，false=非客户端错误
     */
    public boolean isClientError() {
        return this.code != null && this.code >= 400 && this.code < 500;
    }

    /**
     * 判断响应是否为服务器错误状态
     * <p>判断规则：状态码在[500, 600)区间内（符合HTTP服务器错误码规范）</p>
     * <p>适用场景：快速定位服务器端问题（如代码bug、数据库异常）</p>
     *
     * @return true=服务器错误，false=非服务器错误
     */
    public boolean isServerError() {
        return this.code != null && this.code >= 500;
    }

    /**
     * 重写toString方法
     * <p>用于日志打印、调试时清晰展示Result对象的所有属性值，避免默认toString的模糊输出</p>
     *
     * @return 包含code、message、data、timestamp的字符串
     */
    @Override
    public String toString() {
        return "Result{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", timestamp=" + timestamp +
                '}';
    }
}
