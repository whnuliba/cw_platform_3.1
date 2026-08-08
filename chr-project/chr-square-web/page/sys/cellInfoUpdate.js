layui.use(['form', 'layedit', 'laydate', 'form', 'layer', 'table', 'laytpl', 'httputil', 'common'], function () {
    var form = layui.form
        , layer = layui.layer
        , layedit = layui.layedit
        , $ = layui.jquery
        , httputil = layui.httputil
        , common = layui.common
        , table = layui.table
        , laydate = layui.laydate;
    let OrderAndLineAndCellType = ['cellTypeId', 'lineId', 'orderId'];
    for (let i = 0; i < OrderAndLineAndCellType.length; i++) {
        let json = getRequestDataAndRequestUrl(OrderAndLineAndCellType[i]);
        let id = OrderAndLineAndCellType[i];
        if (id == 'orderId') {
            json['param']['requestData']['status'] = 0;
        }
        httputil.postDaemon({
            url: common.fmsPath(json['url']),
            data: JSON.stringify(json['param'])
        }, function (result) {
            data = result.data;
            console.log(data)
            for (let i = 0; i < data.length; i++) {
                if ('cellTypeId' === id) {
                    if (i == 0) {
                        $('#' + id).append('<option value="" >请选择电芯型号</option>')
                    }
                    $('#' + id).append('<option value="' + data[i]['id'] + '" id="' + data[i]['id'] + '">' + data[i]['productName'] + '</option>')
                } else if ('lineId' === id) {
                    if (i == 0) {
                        $('#' + id).append('<option value="" >请选择线体</option>')
                    }
                    $('#' + id).append('<option value="' + data[i]['id'] + '">' + data[i]['lineNo'] + '</option>')
                } else if ('orderId' === id) {
                    if (i == 0) {
                        $('#' + id).append('<option value="" >请选择工单</option>')
                    }
                    $('#' + id).append('<option value="' + data[i]['id'] + '">' + data[i]['orderNo'] + '</option>')
                }
            }
            form.render();
        }, function () {

        });
    }

    function getRequestDataAndRequestUrl(id) {
        let returnMap = {};
        switch (id) {
            case 'cellTypeId' :
                returnMap['url'] = '/cell-type/list';
                returnMap['param'] = JSON.parse('{"current":1,"col":"cellType","pageSize":99999,"requestData":{}}');
                return returnMap;
                break;
            case 'lineId' :
                returnMap['url'] = '/line/list';
                returnMap['param'] = JSON.parse('{"current":1,"col":"lineNo","pageSize":99999,"requestData":{}}');
                return returnMap;
                break;
            case 'orderId' :
                returnMap['url'] = '/order/get-orders';
                returnMap['param'] = JSON.parse('{"current":1,"col":"orderNo","pageSize":99999,"requestData":{"state":0}}');
                return returnMap;
                break;
        }
    }

    $('#updateCellInfo').bind('click', function () {
        layer.confirm('你确定要修改电芯信息吗，修改有风险，操作需谨慎', { icon: 3, title: '提示信息' }, function (index) {
            let lineId = $('.lineId').val();
            let cellTypeId = $('.cellTypeId').val();
            let orderId = $('.orderId').val();
            let cellBarCode = $('.cellBarCode').val();
            httputil.post({
                url: common.fmsPath("/cell/cell-updateLineOrderType"),
                data: JSON.stringify({
                    data: {lineId: lineId, cellTypeId: cellTypeId, orderId: orderId, cellBarCode: cellBarCode}
                })
            }, function (result) {
            }, function () {
            });
            layer.close(index)
        });
    })
    $('.reloadParam').bind('click', function () {
        clearParam();
    })

    function clearParam() {
        $(".layui-input").val("");
        $(".cellTypeId option:first").prop("selected", 'selected');
        $(".lineId option:first").prop("selected", 'selected');
        $(".orderId option:first").prop("selected", 'selected');
    }

});