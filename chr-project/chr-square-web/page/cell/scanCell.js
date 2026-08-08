layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        table = layui.table;
    $("#cellBarCode1").focus();

    var cellBarCode = $("#cellBarCode").val();
    var cellStates = [];
    var cells = [];
    var cellInfo;
    httputil.postDaemon({url: common.fmsPath("/constant/cell-state")}, function (data) {
        cellStates = data;
        cellInfo =initTable();
    }, function (err) {
    });
    function  getWhere(){
        var cellBar =  $("#cellBarCode").val();
        return {
            data:cellBar
        }
    }


    var cellBarCodesList = table.render({
        elem: "#cellbarCodesList",
        //url:  common.fmsPath("/cell/guest/getcells_process_flows"),
        loading:false,
        data:cells,
        toolbar:true,
        cols: [[
            { field: 'cellBarCode', title: '条码',width:200, align: 'center' },
            { field: 'cellState', title: '状态', align: 'center',templet: function (d) {
            var a = common.parseValue(cellStates, d.cellState);
             if (a) return a.name;
             return d;
             } },
            { field: 'processName', title: '工序', align: 'center' },
            { field: 'remark', title: '原因', align: 'center' },

        ]]
        // , skin: 'row' //表格风格
        , even: true
        ,size: 'sm'
        , page: false //是否显示分页
        , limits: [10, 15, 24]
        , limit:50 //每页默认显示的数量
    });

    var tableIns = table.render({
        elem: "#cellFlowList",
        url:  common.fmsPath("/cell/guest/scan_process_list"),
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
            }
            return {
                "count": 0,
                "code": 0, //解析接口状态
                "data": [] //解析数据列表
            }
        },
        contentType: "application/json",

        where: {
            data: cellBarCode
        },
        request: {
            pageName:'current',
            limitName:'pageSize'
        },
        // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
        defaultToolbar: ['filter', 'exports', 'print', { //自定义头部工具栏右侧图标。如无需自定义，去除该参数即可
            title: '提示'
            ,layEvent: 'LAYTABLE_TIPS'
            ,icon: 'layui-icon-tips'
        }],
        cols: [[
            {field:'index', title: '序号', width: 60,align: "center", templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'cellBarCode', title: '电芯条码', minWidth: 200, align: "center" },
            { field: 'processCode',hide:true, title: '工序编码',align: 'center' },
            { field: 'processName', title: '工序',align: 'center' },
            { field: 'inStation', title: '入站时间',minWidth: 150, align: 'center' },
            { field: 'outStation', title: '出站时间',minWidth: 150, align: 'center' },
            { field: 'cellState',hide:true, title: '电芯状态', align: 'center' },
            { field: 'cellStateName', title: '状态',minWidth: 100, align: 'center' },
            { field: 'name1', title: '名称',minWidth: 100, align: 'center' },
            { field: 'value1', title: '值',minWidth: 60, align: 'center' },
            { field: 'name2', title: '名称',minWidth: 100, align: 'center' },
            { field: 'value2', title: '值',minWidth: 60, align: 'center' },
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , page: false //是否显示分页
        , limits: [10, 15, 24]
        ,size: 'sm'
        , limit:100 //每页默认显示的数量
    });
    function contains(arr, obj) {
        var i = arr.length;
        while (i--) {
            if (arr[i] === obj) {
                return true;
            }
        }
        return false;
    }
    Array.prototype.contains = function (obj) {
        var i = this.length;
        while (i--) {
            if (this[i] === obj) {
                return true;
            }
        }
        return false;
    }

    Array.prototype.containsCellBarCode = function (obj) {
        var i = this.length;
        while (i--) {
            if (this[i].cellBarCode === obj) {
                return true;
            }
        }
        return false;
    }

    function initTable() {
        return table.render({
            elem: "#cellInfo",
            url: common.fmsPath("/cell/guest/scan_cell_prop"),
            method: "post",
            parseData: function (res) {
                var code = 0;
                if (res.code == 200) {
                    code = 0;
                    var reData = res.data;
                    if(!cells.containsCellBarCode(reData.cellBarCode)){
                        cells.unshift(reData);
                    }
                    cellBarCodesList.reload('data');
                    return {
                        "count": res.data.total,
                        "code": code, //解析接口状态
                        "data": [reData] //解析数据列表
                    }
                } else if (res.code == 401) {
                    layer.alert("访问拒绝" + res.data, {icon: 6});
                } else if (res.code == 402) {
                    common.reloadLoginPage();
                }
                return {
                    "count": 0,
                    "code": 0, //解析接口状态
                    "data": [] //解析数据列表
                }
            },
            contentType: "application/json",
            request: {
                pageName: 'current',
                limitName: 'pageSize'
            },
            loading: false,
            where: {data:$("#cellBarCode").val()},
            cols: [[
                {
                    field: 'index', title: '序号', width: 60, align: "center", templet: function (d) {
                        return d.LAY_INDEX;
                    }
                },
                {field: 'id', title: 'id', hide: true, minWidth: 100, align: "center"},
                {field: 'cellBarCode', title: '电芯条码', minWidth: 220, align: "center"},
                {field: 'processName', title: '当前工序', minWidth: 150, align: 'center'},
                {field: 'cellState', title: '电芯状态', hide: true, align: 'center'},
                {
                    field: 'cellStateName', width: 200,title: '电芯状态', align: 'center', templet: function (d) {
                        var a = common.parseValue(cellStates, d.cellState);
                        if (a) return a.name;
                        return d;
                    }
                },
                {field: 'errorCode', title: '异常码', minWidth: 100, align: 'center'},
                {field: 'remark', title: '原因', minWidth: 150, align: 'left'},
                {field: 'firstInjectWeight', title: '一注前重', minWidth: 100, align: 'right'},
                {field: 'secondInjectWeight', title: '二注后重',width: 100, align: 'right'},
                {field: 'ocv1', title: 'ocv1',width: 100, align: 'right'},
                {field: 'ir1', title: 'ir1',width: 80, align: 'right'},
                {field: 'ocv2', title: 'ocv2',width: 100, align: 'right'},
                {field: 'ir2', title: 'ir2',width: 80, align: 'right'},
                {field: 'k1', title: 'K值',width: 120, align: 'right'},
                {field: 'ocv3', title: 'ocv3',width: 100, align: 'right'},
                {field: 'ir3', title: 'ir3',width: 80, align: 'right'},
                {field: 'dcr1', title: 'dcr1',width: 100, align: 'right'},
                {field: 'dcrOcv1', title: 'dcrOcv1',width: 100, align: 'right'},
                {field: 'capacity', title: '容量',width: 150, align: 'right'},
                {field: 'stopProcessName', minWidth: 150, title: '拦截工序', align: 'center'},
                {field: 'reason', title: '拦截原因', minWidth: 100, align: 'center'}
            ]]
            // , skin: 'row' //表格风格
            // , skin: 'row' //表格风格
            , even: true
            , page: false //是否显示分页
            , limits: [10, 15, 24]
            ,size: 'sm'
            , limit:100 //每页默认显示的数量
        });
    }

    $('#cellBarCode1').bind('keyup', function(event) {
        if (event.keyCode == "13") {
           $("#cellBarCode").val($("#cellBarCode1").val());
           $("#cellBarCode1").val("");
           $("#cellBarCode1").focus();
            //回车执行查询
            cellInfo.reload({
                where: getWhere()
            }, 'data');
            tableIns.reload({
                where: getWhere()
            }, 'data');
        }
    });


    $("#cellBarCode1").bind("input propertychange",function(d){
        //正在表达式判断托盘
        var cel = $("#cellBarCode1").val();
        if(cel.length==24){
            $("#cellBarCode").val($("#cellBarCode1").val());
            $("#cellBarCode1").val("");
            $("#cellBarCode1").focus();
            cellInfo.reload({
                where: getWhere()
            }, 'data');
            tableIns.reload({
                where: getWhere()
            }, 'data');
        }
    })

    table.on('row(cellbarCodesList)', function(obj){
        var data = obj.data;
        var trayNo = data.cellBarCode;
        $("#cellBarCode").val(trayNo);
        $("#cellBarCode1").val("");
        $("#cellBarCode1").focus();
        cellInfo.reload({
            where: getWhere()
        }, 'data');
        tableIns.reload({
            where: getWhere()
        }, 'data');

    });
    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        cells.length = 0;
        cellBarCodesList.reload('data');
        $("#cellBarCode").val("");
        $("#cellBarCode1").val("");
        $("#cellBarCode1").focus();
    });
    //列表操作
    table.on('tool(cellFlowList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'query-device') { //编辑
            //addProcessInfo(data);
        }
    });

})
