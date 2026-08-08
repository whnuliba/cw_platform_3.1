layui.define(['jquery','layer'],function(exports) {
     //同意处理取消
    var $=layui.jquery;
    $(".chr-cancel").bind("click",function(){
        var index = parent.layer.getFrameIndex(window.name);
        parent.layer.close(index);
    });
    var common = {
        authRoot:"/c-mes-auth",
        taskRoot:"/c-mes-task",
        fmsRoot:"/c-mes-fms",
        fmsHisRoot:"/c-mes-archive",
        wcsRoot:"/c-mes-wcs",
        serverRoot:"/c-mes-server",
        modelRoot:"/page/model/",
        authPath:function(path){
           return this.authRoot+path;
        },
        taskPath:function(path){
            return this.taskRoot+path;
        }
        ,
        fmsPath:function(path){
            return this.fmsRoot+path;
        },
        fmsHisPath:function(path){
            return this.fmsHisRoot+path;
        },
        wcsPath:function(path){
            return this.wcsRoot+path;
        },
        serverPath:function(path){
          return this.serverRoot+path;
        }
        ,modelPath:function(path,suffix){
            return this.modelRoot+path+"."+suffix+"?v="+(new Date()).getMilliseconds();
        },
        parseValue:function(arr,val){
            for(var i in arr){
                if(arr[i].value===val)
                    return arr[i];
            }
            return val;
        },
        reloadLoginPage:function(){
            if(window.parent != this.window){
                window.parent.location.href = "/page/login/login.html";
            }else{
                window.location.href = "/page/login/login.html";
            }
        }
        ,sysCode:function(){
            var code =
                {
                    WMS:"仓储管理",
                    WCS:"调度管理",
                    FMS:"化成系统",
                    PM:"生产信息",
                    BI:"报表中心",
                    TPM:"历史查询"
                };
            return code;
        }

    }
   exports("common",common)
})