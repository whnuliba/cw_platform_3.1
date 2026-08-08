layui.define(['jquery','layer'],function(exports) {
    "use strict";
    let $ = layui.jquery,
    layer = parent.layer === undefined ? layui.layer : top.layer;
        let defaultConfig = {
        type: 'POST',
        contentType: 'application/json',
        //dataType: 'json',
        headers:{Authorization:"Bearer "+ (layui.data("userInfo")==null?"":layui.data("userInfo").currentUserToken)} ||{}
        }

    let httputil = {
        post:function(c,callback,failure){
            let config = $.extend({}, defaultConfig, c);
            var index = top.layer.msg('数据提交中，请稍候',{icon: 16,time:false,shade:0.8});
            $.ajax({
                ...config,
                success: function (data) {
                    if(data.code==401){
                        layer.alert("权限不足，请联系管理员", { icon: 6 }, function (index) {
                            //关闭当前frame
                            layer.close(index);
                        });
                        return ;
                    }
                    else if(data.code==402)
                    {
                        layer.alert("当前请求已过期，请重新登录", { icon: 6 }, function (index) {
                        //关闭当前frame
                        layer.close(index);
                    });
                        window.location.href = "/page/login/login.html";
                    }
                    else  if (data.code==200 && typeof callback==="function") {
                        callback(data.data);
                    }else if(typeof failure !="undefined" &&  typeof failure==="function"){
                        layer.alert("请求失败"+data.data, { icon: 6 }, function (index) {
                            //关闭当前frame
                            layer.close(index);
                        });
                        failure(data);
                    }
                    layer.close(index);
                },
                complete: function (data) {
                    layer.close(index);
                    top.layer.close(index);
                    layer.closeAll("iframe");
                    //刷新父页面
                    //parent.location.reload();
                },
                error:function(data,e){
                    layer.alert("请求失败", { icon: 6 }, function (index) {
                        //关闭当前frame
                        layer.close(index);
                    });
                    if(typeof failure !="undefined" &&  typeof failure==="function"){
                        failure(data.data);
                    }
                }
            })
        },
        postDaemon:function(c,callback,failure){
            let config = $.extend({}, defaultConfig, c);
            $.ajax({
                ...config,
                success: function (data) {
                    if (data.code==200 && typeof callback==="function") {
                        callback(data.data);
                    }
                    else if(data.code==402)
                    {
                        layer.alert("当前请求已过期，请重新登录", { icon: 6 }, function (index) {
                            //关闭当前frame
                            layer.close(index);
                        });
                        window.location.href = "/page/login/login.html";
                    }
                    else if(typeof failure !="undefined" &&  typeof failure==="function"){
                        failure(data.data);
                    }
                },
                complete: function (data) {

                },
                error:function(data){
                    if(typeof failure !="undefined" &&  typeof failure==="function")
                      failure(data.data);
                }
            })
        }
    }
    exports('httputil', httputil);
});