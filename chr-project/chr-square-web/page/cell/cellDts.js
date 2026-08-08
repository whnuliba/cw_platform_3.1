layui.use(['form', 'layedit', 'laydate','form', 'layer', 'table', 'laytpl','httputil','common'], function(){
    var form = layui.form
    ,layer = layui.layer
    ,layedit = layui.layedit
    ,$ = layui.jquery
    ,httputil = layui.httputil
    ,common = layui.common
     ,table=  layui.table
    ,laydate = layui.laydate;

    //日期
    laydate.render({
    elem: '#date'
});
    laydate.render({
    elem: '#date1'
});
    var tableIns = table.render({
        elem: "#cellFlowList",
        //url:  common.fmsPath("/cell/guest/getcells_process_flows"),
        method: "post",
        loading:false,
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data;
                return {
                    "code": code, //解析接口状态
                    "data": reData //解析数据列表
                }
            } else if (res.code == 401) {
                layer.alert("访问拒绝"+res.data, { icon: 6 });
            }else if (res.code == 402){
                window.location.href = "/page/login/login.html";
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        contentType: "application/json",
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        toolbar:false,
        cols: [[
            { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
            { field: 'processCode', title: '工序编码',hide:true, align: 'center' },
            { field: 'processNameType', title: '工序名称', align: 'center' },
            { field: 'inStation', title: '入站时间',minWidth: 150, align: 'center' },
            { field: 'outStation', title: '出站时间',minWidth: 150, align: 'center' }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        ,size: 'sm'
        , page: false //是否显示分页
        , limits: [10, 15, 24]
        , limit:24 //每页默认显示的数量
    });
    $("#trayCode").bind("input propertychange",function(d){
        //正在表达式判断托盘
        var trayCode = $(this).val();
        if(trayCode.length==10){
            createTrayView(trayCode);
        }
    })
    var getChannel = (arr,channel)=>{
        for(var i in arr){
            if(arr[i].channel==channel)
              return arr[i];
      }
      return null;
    }
    var channelBoxEvent = (obj,cell)=>{
        $("#right-cellBarCode").text(cell.cellBarCode);
        $("#right-cellType").text(cell.cellType);
        $("#right-orderNo").text(cell.orderNo);
        $("#right-lineNo").text(cell.lineNo);
        //渲染流程数据
        tableIns.reload({
            where: {
                data: cell.cellBarCode
            },
            url:  common.fmsPath("/cell/guest/getcells_process_flows")
        },'data')
    }
    function createTrayView(trayCode){
        var trayNo = trayCode;//$("#trayCode").val();
        if(trayNo==null || trayNo==""){
            layer.alert("托盘条码不能为空", { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
        }
        $(".cell-main").empty();
        httputil.postDaemon({
            url: common.fmsPath("/tool/guest/tray_no_list"),
            data: JSON.stringify({data:trayNo})},function(data){
            if(data==null || data.length==0)
            {
                layer.alert("当前托盘"+trayNo+"还没有组盘记录，请检查", { icon: 6 }, function (index) {
                    //关闭当前frame
                    layer.close(index);
                });

                return;
            }
            var length = data[0].length;
            var width = data[0].width;
            $("#length").val(length);
            $("#width").val(width);
            var channel =0;
            //取消之前的事件绑定
            //if(typeof $(".cell-dts-col")!="undefined")
            $(".cell-dts-col").unbind("click");
            for(var i=0;i<width;i++){
                var rowDiv = $("<div class='cell-dts-row'></div>");
                for(var j = 0;j<length;j++){
                    channel++;
                    var cellinfo = getChannel(data,channel);
                    var collDiv = $("<div class='cell-dts-col' id='cell-dts-col_"+channel+"'></div>")
                    var _barcode=$("<div class='cell-dts-col_barcode' id='cell-dts-col_barcode_"+channel+"'>"+channel+"</div>");
                    $(collDiv).append(_barcode)
                    if(cellinfo!=null)
                    {
                        $(collDiv).data("cellBarCode",cellinfo);
                        $(collDiv).bind("click",function(){
                            var cellBarCode = $(this).data("cellBarCode");
                            channelBoxEvent($(this),cellBarCode);
                        });
                    }
                   $(rowDiv).append(collDiv);
                }
                $(".cell-main").append(rowDiv);
            }
            var _h= ($(".cell-main").height()-3*width-100)/width
            $(".cell-dts-row").css({height:_h});
            $(".cell-dts-col").css({height:_h});
            $(".cell-dts-col").css({width:(($(".cell-main").width()-3*length)/length)});
        },function(data){
            layer.alert("当前托盘"+trayNo+"还没有组盘记录，请检查", { icon: 6 }, function (index) {
                //关闭当前frame
                layer.close(index);
            });
        });
    }

    //创建托盘


    //创建一个编辑器

    form.on('checkbox(cellProp)', function(data){
        var vl = $(data.elem).attr("id");//data.value;
        var val =data.value;
        if(!data.elem.checked){
            $(".cell-dts-col_"+vl).remove();
            return;
        }
        var trayNo = $("#trayCode").val();
        if(trayNo==null || trayNo==""){
            layer.alert("托盘条码不能为空", { icon: 6 }, function (index) {
                //关闭当前frame
                $("#"+vl).prop("checked", false);
                form.render('checkbox');
                layer.close(index);
            });
            return;
        }

        var _data={data:{cellProcess:data.value,trayCode:trayNo}};
        httputil.postDaemon({
            url: common.fmsPath("/cell/guest/getcells_process_value"),
            data: JSON.stringify(_data)},function(data){
            if(typeof data ==="object" && data.length==0)
            {
                layer.alert("当前"+vl+"不存在", { icon: 6 }, function (index) {
                    //关闭当前frame
                    $("#"+vl).prop("checked", false);
                    form.render('checkbox');
                    layer.close(index);
                });
            }
            $(data).each(function(i,d){
                var _data=$("<div class='cell-dts-col_data cell-dts-col_"+vl+"'  id='cell-dts-col_v_"+vl+"_"+d.channel+"'>"+d.val1+"</div>");
                $("#cell-dts-col_"+d.channel).append(_data);
            });
        },function(data){
            layer.alert("当前"+vl+"不存在", { icon: 6 }, function (index) {
                //关闭当前frame
                $("#"+vl).prop("checked", false);
                form.render('checkbox');
                layer.close(index);
            });
        });
    });


    //1初始化时 自动带入一次注意
    //2根据选择填充数据
    //3拉取电芯流转流程






    var editIndex = layedit.build('LAY_demo_editor');

    //自定义验证规则
    form.verify({
    title: function(value){
    if(value.length < 5){
    return '标题至少得5个字符啊';
}
}
    ,pass: [
    /^[\S]{6,12}$/
    ,'密码必须6到12位，且不能出现空格'
    ]
    ,content: function(value){
    layedit.sync(editIndex);
}
});
    //监听指定开关
    form.on('switch(switchTest)', function(data){
    layer.msg('开关checked：'+ (this.checked ? 'true' : 'false'), {
    offset: '6px'
});
    layer.tips('温馨提示：请注意开关状态的文字可以随意定义，而不仅仅是ON|OFF', data.othis)
});

    //监听提交
    form.on('submit(demo1)', function(data){
    layer.alert(JSON.stringify(data.field), {
    title: '最终的提交信息'
})
    return false;
});

    //表单赋值
    layui.$('#LAY-component-form-setval').on('click', function(){
    form.val('example', {
    "username": "贤心" // "name": "value"
    ,"password": "123456"
    ,"interest": 1
    ,"like[write]": true //复选框选中状态
    ,"close": true //开关状态
    ,"sex": "女"
    ,"desc": "我爱 layui"
});
});

    //表单取值
    layui.$('#LAY-component-form-getval').on('click', function(){
    var data = form.val('example');
    alert(JSON.stringify(data));
});

});
