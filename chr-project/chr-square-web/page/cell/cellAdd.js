layui.use(['form', 'layer', 'httputil', 'common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        common = layui.common,
        httputil = layui.httputil,
        paramId = {};

    httputil.postDaemon({
        url: common.fmsPath('/constant/cell-state')
    }, function (data) {
        for (let i = 0; i < data.length; i++) {
            $('.cellState').append('<option value="' + data[i]['value'] + '">' + data[i]['name'] + '</option>')
        }
        form.render();
    });

    /**初始话数据*/
    $(".checkOption").each(function () {
        let id = $(this)[0].id;
        let json = getRequestDataAndRequestUrl(id, '');
        if ('orderId' === id) {
            json['param']['requestData']['status'] = 0;
        }
        httputil.postDaemon({
            url: common.fmsPath(json['url']),
            data: JSON.stringify(json['param'])
        }, function (result) {
            data = result.data;
            for (let i = 0; i < data.length; i++) {
                if ('cellTypeId' === id) {
                    if (i == 0) {
                        $('#' + id).append('<option value="" >请选择电芯型号</option>')
                        initProcessId(data[i].id);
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
        })
    })

    function initProcessId(cellId) {
        httputil.postDaemon({
            url: common.fmsPath('/process-flow/process-flow-cell_id'),
            data: JSON.stringify({
                cellId: cellId
            })
        }, function (data) {
            for (let i = 0; i < data.length; i++) {
                $('.processId').append('<option value="' + data[i]['processId'] + '">' + data[i]['processName'] + '</option>')
            }
            if (data.length == 0) {
                $('.processId').html('<option value="">选择当前工序</option>')
            }
            form.render();
        })
    }

    form.on('select(cellTypeId)', function (data) {
        let cellId = data.elem.selectedOptions[0].id;
        initProcessId(cellId);
    })

    $(".check").bind("input", function (param) {
        let updateState = $(this);
        let id = $(this)[0].id;
        let value = $(this).val();
        let json = getRequestDataAndRequestUrl(id, value);
        httputil.postDaemon({
            url: common.fmsPath(json['url']),
            data: JSON.stringify(json['param'])
        }, function (data) {
            if (data.total > 0 && returnConfirmStatus(data.data, value, json)) {
                updateState.parent().find("i").html("&#x1005;")
                updateState.parent().find("i").css({"display": "block", "color": "green"})
            } else {
                updateState.parent().find("i").html("&#x1007;")
                updateState.parent().find("i").css({"display": "block", "color": "red"})
            }
            if (value.length == 0) {
                updateState.parent().find("i").css("display", "none")
            }
        }, function (error) {
            updateState.parent().find("i").html("&#x1007;")
            updateState.parent().find("i").css({"display": "block", "color": "red"})
        });
    })

    function returnConfirmStatus(data, value, json) {
        for (let i = 0; i < data.length; i++) {
            if (data[i][json['param']['col']] === value) {
                return true;
            }
        }
        return false;
    }

    window.addCell = function () {
        let param = {};
        $('.paramS').each(function () {
            if($(this).val().length < 1 && param[$(this).attr('id')] !== 'trayId'){
                layer.msg($(this).parent().parent().find('label').html() + '为空,请选择或输入！');
                return false;
            }
            param[$(this).attr('id')] = $(this).val();
        })
        httputil.post({
            url: common.fmsPath('/cell/manualSave'),
            data: JSON.stringify({data:param})
        }, function (data) {
            if (data > 0) {
                layer.closeAll("iframe");
                parent.location.reload();
            } else {
                layer.alert('添加失败，请重新添加！');
            }
        },function (data) {
        })
    }

    function addCheck(paramId) {
        if (paramId['cellBarCode'].length < 1) {
            layer.alert('电芯条码为空，请输入！');
            return true;
        }
        if (paramId['processId'].length < 1) {
            layer.alert('当前工序未选择，请选择！');
            return true;
        }
        if (paramId['cellState'].length < 1) {
            layer.alert('电芯状态未选择，请选择！');
            return true;
        }
        if (paramId['firstInjectWeight'].length < 1) {
            layer.alert('一次注液量为空，请输入！');
            return true;
        }
        return false;
    }

    function getRequestDataAndRequestUrl(id, value) {
        let returnMap = {};
        switch (id) {
            case 'cellTypeId' :
                returnMap['url'] = '/cell-type/list';
                returnMap['param'] = JSON.parse('{"current":1,"col":"cellType","pageSize":99999,"requestData":{"cellType":"' + value + '"}}');
                return returnMap;
                break;
            case 'trayId' :
                returnMap['url'] = '/tool/list';
                returnMap['param'] = JSON.parse('{"current":1,"col":"trayNo","pageSize":99999,"requestData":{"trayNo":"' + value + '"}}');
                return returnMap;
                break;
            case 'lineId' :
                returnMap['url'] = '/line/list';
                returnMap['param'] = JSON.parse('{"current":1,"col":"lineNo","pageSize":99999,"requestData":{"lineNo":"' + value + '"}}');
                return returnMap;
                break;
            case 'orderId' :
                returnMap['url'] = '/order/get-orders';
                returnMap['param'] = JSON.parse('{"current":1,"col":"orderNo","pageSize":99999,"requestData":{"orderNo":"' + value + '"}}');
                return returnMap;
                break;
        }
    }
})