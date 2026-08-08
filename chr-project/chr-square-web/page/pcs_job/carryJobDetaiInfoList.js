layui.use(['form', 'layer', 'table', 'laytpl','httputil','common','constPcs'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        constPcs = layui.constPcs,
        table = layui.table;

    var JobId = $("#JobId").val();

    var tableIns = table.render({
        elem: "#carryJobDetailInfoList",
        url:  common.wcsPath("/JobData/guest/GetCarryJobItem"),
        method: "post",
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
                common.reloadLoginPage();
            } else if(res.code == 500) {
                layer.alert('请求失败！' + res.data)
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        contentType: "application/json",

        where: {
            data: JobId
        },
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        cols: [[
            {
                field: 'SortNum', title: '状态', align: 'center', width: 60, templet: function (data) {
                    return data['UseState'] == 1 ? "<i class='layui-icon' style='color: green'>&#xe617;</i>" : "<i class='layui-icon' style='color: red'>&#xe617;</i>";
                }
            },
            {field:'index', title: '序号', width: 60,align: "center", templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'Id', title: 'Id',hide:true, minWidth: 100, align: "center" },
            { field: 'JobId', title: 'JobId',hide:true, align: 'center' },
            { field: 'RoadName', title: ' 路径名称', align: 'center',width:200 },
            { field: 'FromLocName ', title: '起始位置', align: 'center',width:200 },
            { field: 'ToLocName ', title: '目标位置', align: 'center',width:200 },
            { field: 'CarryNum  ', title: '搬运顺序', align: 'center',width:200 },
            { field: 'UseState  ', title: '使用状态', align: 'center',width:200, templet: function (data) {
                    return constPcs.GetName(data['UseState'],"GetUseState");
                } },
            /* { field: 'BeforeMinutes', title: 'BeforeMinutes', align: 'center',width:200 },
             { field: 'CacheCount', title: 'CacheCount', align: 'center',width:200 },
             { field: 'CarryNum', title: 'CarryNum', align: 'center',width:200 },
             { field: 'CarryPriority', title: 'CarryPriority', align: 'center',width:200 },
             { field: 'CarryRoadUseState', title: 'CarryRoadUseState', align: 'center',width:200 },
             { field: 'CarryType', title: 'CarryType', align: 'center',width:200 },
             { field: 'CreateTaskAfter', title: 'CreateTaskAfter', align: 'center',width:200 },
             { field: 'CreateTaskBefore', title: 'CreateTaskBefore', align: 'center',width:200 },
             { field: 'FinishTaskAfter', title: 'FinishTaskAfter', align: 'center',width:200 },
             { field: 'FinishTaskBefore', title: 'FinishTaskBefore', align: 'center',width:200 },
             { field: 'FromCleanState', title: 'FromCleanState', align: 'center',width:200 },
             { field: 'FromCodeState', title: 'FromCodeState', align: 'center',width:200 },

             { field: 'FromLocFinder', title: 'FromLocFinder', align: 'center',width:200 },
             { field: 'FromLocId', title: 'FromLocId', align: 'center',width:200 },
             { field: 'FromLocName', title: 'FromLocName', align: 'center',width:200 },
             { field: 'FromLocType', title: 'FromLocType', align: 'center',width:200 },
             { field: 'FromMatlState', title: 'FromMatlState', align: 'center',width:200 },
             { field: 'FromMesState', title: 'FromMesState', align: 'center',width:200 },
             { field: 'MatlCateName', title: 'MatlCateName', align: 'center',width:200 },
             { field: 'MatlCateId', title: 'MatlCateId', align: 'center',width:200 },
             { field: 'MatlCateName', title: 'MatlCateName', align: 'center',width:200 },
             { field: 'PltCateId', title: 'PltCateId', align: 'center',width:200 },
             { field: 'PltCateName', title: 'PltCateName', align: 'center',width:200 },
             { field: 'PltFunc', title: 'PltFunc', align: 'center',width:200 },
             { field: 'PostTaskAfter', title: 'PostTaskAfter', align: 'center',width:200 },
             { field: 'PostTaskBefore', title: 'PostTaskBefore', align: 'center',width:200 },
             { field: 'RoadCode', title: 'RoadCode', align: 'center',width:200 },
             { field: 'RoadGroup', title: 'RoadGroup', align: 'center',width:200 },
             { field: 'RoadId', title: 'RoadId', align: 'center',width:200 },
             { field: 'RoadName', title: 'RoadName', align: 'center',width:200 },
             { field: 'SortNum', title: 'SortNum', align: 'center',width:200 },
             { field: 'ToCleanState', title: 'ToCleanState', align: 'center',width:200 },
             { field: 'ToCodeState', title: 'ToCodeState', align: 'center',width:200 },
             { field: 'ToLocFinder', title: 'ToLocFinder', align: 'center',width:200 },
             { field: 'ToLocId', title: 'ToLocId', align: 'center',width:200 },
             { field: 'ToLocName', title: 'ToLocName', align: 'center',width:200 },
             { field: 'ToLocType', title: 'ToLocType', align: 'center',width:200 },
             { field: 'ToMatlState', title: 'ToMatlState', align: 'center',width:200 },
             { field: 'ToMesState', title: 'ToMesState', align: 'center',width:200 },
             { field: 'UseState', title: 'UseState', align: 'center',width:200 },*/
            { title: '操作', minWidth: 175, templet: '#carryJobDetailInfoListBar', fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , height: 'full-20'
        , size: 'sm'
        , page: false //是否显示分页
        , limits: [10, 15, 24]
        , limit:24 //每页默认显示的数量
    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        tableIns.reload({
            where: {
                data: cellId
            }
        },'data')
    });
    function finish(edit){

    }

    function rePost(edit){

    }

    function stateUpdate(edit){
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            area:'400px',
            title: "状态变更",
            type: 2,
            btn: ['提交', '取消'],
            content: "funcUpdeteState.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".JobId").val(edit.Id);
                    body.find(".PostUrl").val('UpdateCarryJobItemUseState');
                    body.find("#cacheCountDiv").css("display","none");
                    form.render();
                }
            },
            yes: function (index, layero) {
                var iframeWin = window[layero.find('iframe')[0]['name']];//得到iframe页的窗口对象
                /**提交变更请求*/
                iframeWin.updateUseState();
            }
        })
    }

    //列表操作
    table.on('tool(carryJobDetailInfoList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent == 'stateUpdate')
        {
            stateUpdate(data);
        }
    });

})
