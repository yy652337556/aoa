package com.example.aoa.commom;

import com.example.aoa.enums.ResultEnum;
import com.example.aoa.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Result<T> {
    private String code;
    private String message;
    private T data;

    /**
     * 创建一个表示成功结果的Result对象，不含具体数据
     *
     * @param <T> 泛型参数，表示Result对象中数据的类型
     * @return Result<T> 返回一个泛型为T的Result对象，状态码和消息固定表示成功
     */
    public static <T> Result<T> success() {
        return new Result<>(ResultEnum.OK.getCode(), ResultEnum.OK.getMessage(), null);
    }

    /**
     * 创建一个表示成功操作的结果对象
     * 该方法用于封装操作成功时的数据和状态信息
     *
     * @param <T>  泛型参数，表示可以传入任意类型的对象
     * @param data 成功操作后返回的数据，可以是任意类型
     * @return 返回一个包含成功状态和数据的Result对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultEnum.OK.getCode(), ResultEnum.OK.getMessage(), data);
    }

    /**
     * 创建一个表示失败操作的结果对象
     *
     * @param <T> 泛型参数，表示Result对象中数据的类型
     * @return 返回一个表示失败操作的结果对象
     */
    public static <T> Result<T> error() {
        return new Result<>(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMessage(), null);
    }

    /**
     * 创建一个表示失败操作的结果对象
     * 此方法用于当操作失败时，返回一个携带错误信息的结果对象
     * 它通过接受一个结果枚举参数来初始化结果对象，枚举中通常包含错误代码和消息
     *
     * @param resultEnum 结果枚举，包含操作的状态码和消息
     * @param <T>        泛型参数，表示结果对象中数据的类型，这里未使用，但保持了API的一致性
     * @return 返回一个表示操作失败的结果对象，包含错误代码、错误消息和null数据
     */
    public static <T> Result<T> error(ResultEnum resultEnum) {
        return new Result<>(resultEnum.getCode(), resultEnum.getMessage(), null);
    }

    public static <T> Result<T> error(String s) {
        return new Result<>(ResultEnum.FAIL.getCode(), s, null);
    }


    public static <T> Result<T> error(ResultEnum resultEnum, String message) {
        return new Result<>(resultEnum.getCode(), message, null);
    }

    public static <T> Result<T> error(ServiceException e) {
        return new Result<>(e.getCode(), e.getMsg(), null);
    }

}
