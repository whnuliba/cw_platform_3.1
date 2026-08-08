layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','soulTable'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        soulTable=layui.soulTable,
        table = layui.table;
    var cron = {};

    var tableIns = table.render({
        elem: "#scheduleList",
        url:  common.taskPath("/schedule/getall"),
        method: "post",
        parseData: function (res) {
            var code = 0;
            if (res.code == 200) {
                code = 0;
                var reData = res.data.data;
                return {
                    "count": res.data.total,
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
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        cols: [[
            {field:'index', title: '序号', width: 80, templet: function(d) {
                    return d.LAY_INDEX;
                },align: "center"},
            { field: 'id', title: 'id',hide:true, minWidth: 150, align: "center" },
            { field: 'scheduleCode', title: '调度编码', minWidth: 150, align: "left" },
            { field: 'scheduleGrpCode', title: '调度组码',minWidth: 150, align: 'left' },
            { field: 'cron', title: '执行周期(Cron)',edit:'text', align: 'center',width:130},
            { field: 'scheduleName', title: '任务名称',edit:'text', align: 'left',width:200},
            {
                field: 'triggerState', title: '状态',width:120, align: 'center', templet: function (d) {
                    /* WAITING:等待   PAUSED:暂停  ACQUIRED:正常执行  BLOCKED：阻塞  ERROR：错误 */
                    if(d.triggerState==='WAITING') return '等待';
                    else if(d.triggerState==='PAUSED') return '暂停';
                    else if(d.triggerState==='ACQUIRED') return '正常执行';
                    else if(d.triggerState==='BLOCKED') return '阻塞';
                    else if(d.triggerState==='ERROR') return '错误';
                    else return d.triggerState==null?"":d.triggerState;
                }
            },
            { field: 'jobClass', title: '执行类',edit:'text', width:500, align: 'left',templet:function (res) {
                    return "<span title='"+res.jobClass+"'>"+res.jobClass+"</span>"
                }  },
            { field: 'createUser', title: '创建人',width:150, align: 'center' },
            { field: 'nextFireTimeStr', title: '下次执行时间',width:150, align: 'center' },
            { field: 'preFireTimeStr', title: '上次执行时间',width:150, align: 'center' },
            { field: 'startTimeStr', title: '开始时间',width:150, align: 'center'},
            // { field: 'formatNextFireTime', title: '下次执行时间', align: 'center',width:150 },
            // { field: 'formatPreFireTime', title: '上次执行时间', align: 'center',width:150 },
            // { field: 'formatStartTime', title: '开始时间', align: 'center',width:150 },
            { field: 'endTimeStr', title: '结束时间',width:150, align: 'center'},
            { field: 'createTime', title: '创建日期', align: 'center',width:150 },
            { title: '操作', minWidth: 300, templet: '#schduleListBar', fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , size:'sm'
        , limit:15 //每页默认显示的数量
    });

    /**重置参数*/
    $(".delAll_btn").click(function () {
        form.val('example',{
            scheduleCode:'',
            scheduleGrpCode:'',
            triggerState:''
        })
    })

    function dateFormat(time){

        var date = new Date(time);
        var year = date.getFullYear();
        var mou = date.getMonth();
        var day = date.getDay();
        var hh = date.getHours();
        var mm = date.getMinutes();
        var ss = date.getSeconds();
        return year+"-"+numFormat(mou)+"-"+numFormat(day)+" "+numFormat(hh)+":"+numFormat(mm)+":"+numFormat(ss)
    }

    function numFormat(num){
        if(num<0)
            return "00";
       if(num>0 && num<10)
           return "0"+num;
       else return num;
    }

    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var scheduleCode =$(".scheduleCode").val();
        var scheduleGrpCode =$(".scheduleGrpCode").val();
        var jobClass =$(".jobClass").val();
        var triggerState =$(".triggerState").val();
        // if ( cellTypeName!= '' || cellType!='') {
        tableIns.reload({
            page: {
                curr: 1 //重新从第 1 页开始
            },
            where: {
                requestData: {scheduleCode:scheduleCode,scheduleGrpCode:scheduleGrpCode,jobClass:jobClass,triggerState:triggerState}
            }
        },'data')
        // } else {
        //  layer.msg("请输入搜索的内容");
        // }
    });

    table.on('edit(scheduleList)', function(obj){ //注：edit是固定事件名，test是table原始容器的属性 lay-filter="对应的值"

        cron=obj.data;
    });
    //添加用户
    function addProcessInfo(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "添加定时任务",
            type: 2,
            content: "scheduleAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".processCode").val(edit.processCode);
                    body.find(".processName").val(edit.processName);
                    body.find(".useState").val(edit.useState);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回工序列表', '.layui-layer-setwin .layui-layer-close', {
                        tips: 3
                    });
                }, 500)
            }
        })
        layui.layer.full(index);
        window.sessionStorage.setItem("index", index);
        //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
        $(window).on("resize", function () {
            layui.layer.full(window.sessionStorage.getItem("index"));
        })
    }
    $(".addNews_btn").click(function () {
        addProcessInfo();
    })
    //列表操作
    table.on('tool(scheduleList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'start') { //编辑
            layer.confirm('你确定要启动该服务？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.taskPath("/schedule/start"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
        else if(layEvent === 'edit'){
            layer.confirm('你确定要修改该服务调度时间？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.taskPath("/schedule/updateCronJobClass"),
                    data: JSON.stringify({data: {id:data.id,cron:data.cron,jobClass:data.jobClass}})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
        else if(layEvent === 'pauseJob'){
            layer.confirm('你确定要暂停该服务？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.taskPath("/schedule/pauseJob"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
        else if (layEvent==='resumeJob'){
            layer.confirm('你确定要恢复该服务？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.taskPath("/schedule/resumeJob"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
        else if (layEvent === 'deleteJob') { //删除
            layer.confirm('确定删除此电芯型号吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.taskPath("/schedule/deleteJob"),
                    data: JSON.stringify({data:data.id})
                },function(data){
                    //刷新父页面
                    tableIns.reload();
                    layer.close(index);
                });
            });
        }
    });

})
