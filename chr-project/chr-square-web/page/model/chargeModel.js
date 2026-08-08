layui.use(['form', 'layer', 'httputil', 'table', 'common'], function () {
    var form = layui.form,
        layer = parent.layer === undefined ? layui.layer : top.layer,
        $ = layui.jquery,
        common = layui.common,
        table = layui.table,
        httputil = layui.httputil;
    var paramCode = "FMS_STEP";
    var selects = [];
    form.on('select(useState)', function (data) {
    });
    var tableIns;
    var dataEntity = [];
    var initData = {
        stepNo: 1,
        stepState: "",
        stepTime: "",
        stepCurrent: "",
        stepVoltage: "",
        stepEndVoltage: "",
        stepEndCurrent: "",
        cycles: "",
        startStep: "",
        endStep: "",
        stepVoltUp: "",
        stepVoltLow: "",
        stepRecordTime: "",
        stepVacuum: ""
    };
    dataEntity.push(initData);
    var currentMaxIdx = 1;

    function initTable() {
        return table.render({
            elem: '#chargeModelList'
            , cols: [[ //标题栏
                {field: 'stepNo', title: '步次', width: 60, edit: 'text'}
                , {
                    field: 'stepState', title: '工步', width: 120, templet: function (d) {
                        var slc = $("<select name='chargeModelSelect' class='chargeModelSelect'" +
                            " lay-filter='chargeModelSelect' lay-verify='required'" +
                            " data-stepState = '" + d.stepState + "' data-step='" + d.stepNo + "' " +
                            " data-value='" + d.stepState + "' ></select>")
                        $(selects).each(function (i, dd) {
                            var opt = $("<option value='" + dd.paramValue + "'>" + dd.paramDsc + "</option>");
                            $(slc).append(opt);
                        });
                        return $("<div></div>").append(slc).html();
                    }
                }
                , {field: 'stepTime', title: '时间(min)', width: 85, edit: 'text'}
                , {field: 'stepCurrent', title: '电流(mA)', width: 80, edit: 'text'}
                , {field: 'stepVoltage', title: '电压(mV)', width: 80, edit: 'text'}
                , {field: 'stepEndVoltage', title: '结束电压(mV)', width: 105, edit: 'text'}
                , {field: 'stepEndCurrent', title: '结束电流(mA)', width: 105, edit: 'text'}
                /*   ,{field: 'cycles', title: '循环次数', width: 80,edit:'text'}
                   ,{field: 'startStep', title: '起始工步', width: 80,edit:'text'}
                   ,{field: 'endStep', title: '截至工步', width: 80,edit:'text'},*/
                , {field: 'stepVoltLow', title: '电压下限保护', width: 105, edit: 'text'},
                , {field: 'stepVoltUp', title: '电压上限保护', width: 105, edit: 'text'},
                , {field: 'stepRecordTime', title: '记录间隔(s)', width: 95, edit: 'text'},
                , {field: 'stepVacuum', title: '真空值(kpa)', width: 95, edit: 'text'},
                {
                    title: '操作', align: 'left', templet: function (d) {
                        var mBtns = "";
                        if (d.stepNo === dataEntity.length)
                            mBtns = " <a class='layui-btn layui-btn-xs' lay-event='add'>新增</a>";
                        mBtns += "<a class='layui-btn layui-btn-xs layui-btn-danger' lay-event='delete'>删除</a>";
                        return mBtns;

                    }, fixed: "right", align: "center"
                }
            ]]
            , data: dataEntity
            , size: "sm"
            , even: true,
            limit: 100
            , done: function (res, curr, count) {
                $(".layui-table-body").css('overflow', 'visible');
                $(".layui-table-box").css('overflow', 'visible');
                $(".layui-table-view").css('overflow', 'visible');
                var tableElem = this.elem.next('.layui-table-view');
                var chargeStep = res.data;
                count || tableElem.find('.layui-table-header').css('overflow', 'auto');
                layui.each(tableElem.find('select[name="chargeModelSelect"]'), function (index, item) {
                    var elem = $(item);
                    for (var idx in chargeStep) {
                        if (chargeStep[idx].stepNo === elem.data('step')) {
                            $(elem).data("entity", chargeStep[idx]);
                        }
                    }
                    elem.val(elem.data('value')).parents('div.layui-table-cell').css('overflow', 'visible');
                    form.render("select");//刷新表单
                });
                for (var i = 0; i < chargeStep.length; i++) {
                    stopInput(chargeStep[i].stepState, i);
                }
            }
        });
    }

    /**禁止输入框输入*/
    function stopInput(chargeStep, i) {
        if ('DC' === chargeStep) {
            $(".layui-table").find('tr[data-index=' + i + ']').find('td').each(function (index) {
                if (index == 4 || index == 6) {
                    colorEdit(1, $(this))
                } else if (index >= 2) {
                    colorEdit(0, $(this))
                }
            });
        }

        if ('Sleep' === chargeStep) {
            $(".layui-table").find('tr[data-index=' + i + ']').find('td').each(function (index) {
                if (index == 3 || index == 4 || index == 5 || index == 6) {
                    colorEdit(1, $(this))
                } else if (index >= 2) {
                    colorEdit(0, $(this))
                }
            });
        }

        if ('CCCV' === chargeStep) {
            $(".layui-table").find('tr[data-index=' + i + ']').find('td').each(function (index) {
                if (index == 5) {
                    colorEdit(1, $(this))
                } else if (index >= 2) {
                    colorEdit(0, $(this))
                }
            });
        }

        if ('CC' === chargeStep) {
            $(".layui-table").find('tr[data-index=' + i + ']').find('td').each(function (index) {
                if (index == 4 || index == 6) {
                    colorEdit(1, $(this))
                } else if (index >= 2) {
                    colorEdit(0, $(this))
                }
            });
        }

        if ('CV' === chargeStep) {
            $(".layui-table").find('tr[data-index=' + i + ']').find('td').each(function (index) {
                if (index == 3 || index == 5) {
                    colorEdit(1, $(this))
                } else if (index >= 2) {
                    colorEdit(0, $(this))
                }
            });
        }
        $(".layui-table").find('tr[data-index=' + i + ']').find('td').each(function (index) {
            if ($(this).find('a').length > 0) {
                colorEdit(1, $(this))
                $(this).css("background", "")
            }
        });
    }


    function colorEdit(index, body) {
        if (index == 1) {
            body.css("background", "#7d7d7d")
            body.css("color", "#7d7d7d")
            body.data('edit', false);
        } else {
            body.data('edit', true);
            body.css("background", "")
            body.css("color", "")
        }
    }

    form.on("submit(addChargeStepAndParam)", function (data) {
        var protect = data.field;
        let checkParam = checkParamUpLow(protect);
        if (!checkParam) {
            return false;
        }
        protect.vacuumEnable = protect.vacuumEnable === 'on' ? 1 : 0;
        $(dataEntity).each(function (i, dd) {
            delete dd.LAY_TABLE_INDEX;
        });
        var postData = {
            pp: protect,
            sp: dataEntity
        }
        var reqData = {
            data: {
                id: $("#id").val(),
                processId: $("#processId").val(),
                flowDtId: $("#flowDtId").val(),
                processContent: JSON.stringify(postData)
            }
        }
        httputil.post({url: common.fmsPath("/process-dts-tmp/add"), data: JSON.stringify(reqData)}, function (data) {
            layer.alert("保存成功", {icon: 6}, function (index) {
                //关闭当前frame
                layer.close(index);
                layer.closeAll("iframe");
                //刷新父页面
                parent.location.reload();
            });
        }, function (err) {

        });
        return false;
    });


    function checkParamUpLow(protect) {
        if (parseInt(protect.chargeCapacityUp) < parseInt(protect.chargeCapacityDown)) {
            layer.msg('充电容量上限小于充电容量下限！');
            return false;
        }
        if (parseInt(protect.dischargeCapacityUp) < parseInt(protect.dischargeCapacityLow)) {
            layer.msg('放电容量上限小于放电容量下限！');
            return false;
        }
        if (parseInt(protect.boardTemperaUp) < parseInt(protect.boardTemperaLow)) {
            layer.msg('驱动板温度上限小于驱动板温度下限！');
            return false;
        }
        if (parseInt(protect.channelTemperaUp) < parseInt(protect.channelTemperaLow)) {
            layer.msg('通道温度上限小于通道温度下限！');
            return false;
        }
        if(parseInt(protect.endCapacityStep) > dataEntity.length)
        {
            layer.msg('容量结束选择工步: ' +protect.endCapacityStep +  '不存在！');
            return false;
        }
        if(parseInt(protect.endVoltgeStep) > dataEntity.length)
        {
            layer.msg('电压结束选择工步:'+protect.endVoltgeStep + '不存在！');
            return false;
        }
        return true;
    }

    function setProtectParam(p) {

    }

    httputil.postDaemon({
        url: common.authPath("/sys/get-param-by-code"),
        data: JSON.stringify({data: paramCode})
    }, function (data) {
        $(data).each(function (i, dd) {
            selects.push(dd);
        });
        //检查当前是否已经存在工艺，若存在则回显
        httputil.postDaemon({
            url: common.fmsPath($("#processFlowTmpUri").val()),
            data: JSON.stringify({data: $("#flowDtId").val()})
        }, function (data) {
            if (typeof data != "undefined" && data) {
                var param = jQuery.parseJSON(data.processContent);
                $("#id").val(data.id);
                if (param) {
                    param.pp.vacuumEnable = param.pp.vacuumEnable == 1 ? 'on' : 0;
                    form.val("charge-form-data-role", param.pp);
                    if (param.pp.vacuumEnable == 0) {
                        $('#vacuumOffRange').attr("disabled", "disabled");
                        $('#vacuumLeakVal').attr("disabled", "disabled");
                        $('#vacuumKeepTime').attr("disabled", "disabled");
                        $('#vacuumKeepVal').attr("disabled", "disabled");
                    } else {
                        $('#vacuumEnable').parent().find('span').css('background-color', '#076BA0')
                        $('#vacuumEnable').parent().find('i').css('color', '#076BA0')
                    }
                    var myEntity = param.sp;
                    if (myEntity.length > 0) {
                        dataEntity.length = 0;
                        $(myEntity).each(function (i, d) {
                            d['stepNo'] = (i + 1)
                            dataEntity.push(d);
                        });
                    }
                }
            }
            tableIns = initTable();
            tableIns.reload();
        }, function (d) {
            tableIns = initTable();
        });
    }, function (d) {
    });
    form.on('select(chargeModelSelect)', function (data) {//修改类型
        stopInput(data.elem.value, data.elem.dataset.step - 1);
        let id = data.elem.dataset.value; //当前数据的id
        let val = data.elem.value; //当前字段变化的值
        var entity = $(data.elem).data("entity");
        entity.stepState = val;
        //修改状态
        //....这里省略一个ajax请求...
        // 传值：表单变化后的值传递到后台数据库进行实时修改，例如，根据id修改这条数据的状态。
    });
    Array.prototype.myIndexOf = function (val) {
        for (var i = 0; i < this.length; i++) {
            if (this[i].stepNo == val.stepNo) return i;
        }
        return -1;
    };
    Array.prototype.myRemove = function (val) {
        var index = this.myIndexOf(val);
        if (index > -1) {
            this.splice(index, 1);
        }
    };
    table.on('tool(chargeModelList)', function (obj) {
        var layEvent = obj.event,
            data = obj.data;
        if (layEvent === 'add') {
            var l = dataEntity.length + 1;
            var myData = {
                stepNo: l,
                stepState: "",
                stepTime: "",
                stepCurrent: "",
                stepVoltage: "",
                stepEndVoltage: "",
                stepEndCurrent: "",
                cycles: "",
                startStep: "",
                endStep: "",
                stepVoltUp: "",
                stepVoltLow: "",
                stepRecordTime: "",
                stepVacuum: ""
            };
            dataEntity.push(myData);
            tableIns.reload();
        }
        else if (layEvent === 'delete') {
            dataEntity.myRemove(data);
            if (dataEntity.length == 0) {
                layer.msg('当前删除项为最后一项，当前行数据清空！')
                dataEntity.myRemove(data);
                dataEntity.push(initData)
            }
            var n = 0;
            for (var i in dataEntity) {
                n++;
                dataEntity[i].stepNo = n;
            }
            tableIns.reload();
        }
    });

    window.checkNum = function (msg) {
        if(msg.attr("id") === 'vacuumKeepVal'){
            return;
        }
        if (msg.val() < 0) {
            layer.msg('输入值小于零,已为您重置为零！');
            msg.val(0)
        }
    }




    form.on('checkbox', function (data) {
        if (!data.elem.checked) {
            $(this).parent().find('span').css('background-color', '')
            $(this).parent().find('i').css('color', '')
            $('#vacuumOffRange').attr("disabled", "disabled");
            $('#vacuumLeakVal').attr("disabled", "disabled");
            $('#vacuumKeepTime').attr("disabled", "disabled");
            $('#vacuumKeepVal').attr("disabled", "disabled");
        } else {
            $(this).parent().find('span').css('background-color', '#076BA0')
            $(this).parent().find('i').css('color', '#076BA0')
            $('#vacuumOffRange').removeAttr("disabled", "disabled");
            $('#vacuumLeakVal').removeAttr("disabled", "disabled");
            $('#vacuumKeepTime').removeAttr("disabled", "disabled");
            $('#vacuumKeepVal').removeAttr("disabled", "disabled");
        }
    })

})

// EQ 就是 EQUAL等于
// NE就是 NOT EQUAL不等于
// GT 就是 GREATER THAN大于
// LT 就是 LESS THAN小于
// GE 就是 GREATER THAN OR EQUAL 大于等于
// LE 就是 LESS THAN OR EQUAL 小于等于