layui.use(['form', 'layer', 'jquery','httputil'], function () {
  var form = layui.form,
    layer = parent.layer === undefined ? layui.layer : top.layer
  $ = layui.jquery,httputil=layui.httputil;

  $(".loginBody .seraph").click(function () {
    layer.msg("欢迎进入C-MES", {
      time: 5000
    });
  })

  //登录按钮
  form.on("submit(login)", function (data) {
   // $(this).text("登录中...").attr("disabled", "disabled").addClass("layui-disabled");
    httputil.postDaemon({url: '/c-mes-auth/auth',data: JSON.stringify(data.field)},function(data){
      layui.data('userInfo', {
        key: 'currentUserToken'
        , value: data.token
      });
      layui.data("currentUser",
          {key:'currentUserInfo',value: data.userInfo});
      window.location.href = "../../index.html";
    },function(error){
      layer.alert("登录失败:"+error, { icon: 6 }, function (index) {
        layer.close(index);
        //location.reload();
      });
    });
    return false;
  })

  //表单输入效果
  $(".loginBody .input-item").click(function (e) {
    e.stopPropagation();
    $(this).addClass("layui-input-focus").find(".layui-input").focus();
  })
  $(".loginBody .layui-form-item .layui-input").focus(function () {
    $(this).parent().addClass("layui-input-focus");
  })
  $(".loginBody .layui-form-item .layui-input").blur(function () {
    $(this).parent().removeClass("layui-input-focus");
    if ($(this).val() != '') {
      $(this).parent().addClass("layui-input-active");
    } else {
      $(this).parent().removeClass("layui-input-active");
    }
  })
})
