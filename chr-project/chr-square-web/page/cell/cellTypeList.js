layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        httputil = layui.httputil,
        common = layui.common,
        laytpl = layui.laytpl,
        table = layui.table;

    var tableIns = table.render({
        elem: "#cellTypeList",
        url:  common.fmsPath("/cell-type/list"),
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
            pageName:'current',
            limitName:'pageSize'
        },
        cols: [[
            {field:'index', title: '序号', width: 80,align: 'center', templet: function(d) {
                    return d.LAY_INDEX;
                }},
            { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
            { field: 'cellType', title: '电芯型号',hide:true, minWidth: 100, align: "center" },
            { field: 'cellTypeName', title: '型号名称',hide:true, align: 'center' },
            { field: 'createTime', title: '创建日期',minWidth:200, align: 'center' },
            { field: 'productName', title: '产品编号', align: 'center' },
            { field: 'productRevision', title: '产品版本', align: 'center' },
            { field: 'description', title: '产品名称', align: 'center' },
            { field: 'productTypeName', title: '产品类型', align: 'center' },
            { field: 'productFamilyName', title: '产品系列', align: 'center' },
            { field: 'materialTypeName', title: '物料组', align: 'center' },
            { field: 'uomName', title: '单位', align: 'center' },
            { field: 'pole', title: '极性', align: 'center' },
            { field: 'workSection', title: '工段', align: 'center' },
            { field: 'inDate', title: '有效期(H)', align: 'center' },
            { field: 'stdStartQty', title: '批量数', align: 'center' },
            { field: 'topLevel', title: '物料最高库存', align: 'center' },
            { field: 'bottomLevel', title: '物料最低库存', align: 'center' },
            { field: 'inventory', title: '库存地点', align: 'center' },
            { title: '操作', minWidth: 175, templet: '#cellTypeListBar', fixed: "right", align: "center" }
        ]]
        // , skin: 'row' //表格风格
        , even: true
        , size : 'sm'
        , page: true //是否显示分页
        , limits: [10, 15, 20]
        , limit:15 //每页默认显示的数量
    });


    //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
    $(".search_btn").on("click", function () {
        var cellType =$(".cellType").val();
        var cellTypeName =$(".cellTypeName").val();
       // if ( cellTypeName!= '' || cellType!='') {
            tableIns.reload({
                page: {
                    curr: 1 //重新从第 1 页开始
                },
                where: {
                    requestData: {cellType:cellType,cellTypeName:cellTypeName}
                }
            },'data')
       // } else {
          //  layer.msg("请输入搜索的内容");
       // }
    });

    //添加用户
    function addCellType(edit) {
        var index = layui.layer.open({
            fix: false, //不固定
            maxmin: true,
            shadeClose: true,
            title: "添加电芯型号",
            type: 2,
            content: "cellTypeAdd.html",
            success: function (layero, index) {
                var body = layui.layer.getChildFrame('body', index);
                if (edit) {
                    body.find(".id").val(edit.id);
                    body.find(".cellType").val(edit.cellType);
                    body.find(".cellTypeName").val(edit.cellTypeName);
                    form.render();
                }
                setTimeout(function () {
                    layui.layer.tips('点击此处返回用户列表', '.layui-layer-setwin .layui-layer-close', {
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
        addCellType();
    })
    //批量删除
    $(".delAll_btn").click(function () {
        $(".cellType").val('');
        $(".cellTypeName").val('');
    })
    //列表操作
    table.on('tool(cellTypeList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'edit') { //编辑
            addCellType(data);
        }  else if (layEvent === 'del') { //删除
            layer.confirm('确定删除此电芯型号吗？', { icon: 3, title: '提示信息' }, function (index) {
                httputil.post({
                    url: common.fmsPath("/cell-type/del"),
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
