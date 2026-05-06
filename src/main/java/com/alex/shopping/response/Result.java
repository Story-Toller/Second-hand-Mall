package com.alex.shopping.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author story
 * @version 1.0
 * @date 12/09/2021 20:56
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Result {
    private boolean success;
    /**
     * 返回状态码
     */
    private int code;

    /**
     * 返回信息
     */
    private String message;

    /**
     * 返回数据
     */
    private Object data;

    public static Result ERROR_403(){
        return new Result(ResultInfo.Error_403);
    }

    public static Result ERROR_404(){
        return new Result(ResultInfo.Error_404);
    }
    public static Result ERROR_405(){
        return new Result(ResultInfo.Error_405);
    }
    public static Result ERROR_504(){
        return new Result(ResultInfo.Error_504);
    }

    public static Result SUCCESS(){
        return new Result(ResultInfo.SUCCESS);
    }

    public static  Result SUCCESS(String message){
        return new Result(ResultInfo.SUCCESS).setMessage(message);
    }
    public static Result FAILED(){
        return new Result(ResultInfo.FAILED);
    }

    public static Result FAILED(String message){
        return new Result(ResultInfo.FAILED).setMessage(message);
    }

    public Result(ResultInfo resultInfo){
        this.success=resultInfo.isSuccess();
        this.code=resultInfo.getCode();
        this.message=resultInfo.getMessage();
    }

}
