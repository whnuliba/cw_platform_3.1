layui.use(['form', 'layer', 'table', 'laytpl','httputil','common'], function () {
  var form = layui.form,
    layer = parent.layer === undefined ? layui.layer : top.layer,
    $ = layui.jquery,
      httputil = layui.httputil,
      common = layui.common,
    laytpl = layui.laytpl,
    table = layui.table;

  var tableIns = table.render({
    elem: "#userList",
    url: "/c-mes-auth/user/list",
    method: "post",
    where:getWhere(),
   // headers:{Authorization:"Bearer "+layui.data("userInfo").currentUserToken},
    parseData: function (res) {
      var code = 0;
      if (res.code == 200) {
        code = 0;
        var reData = res.data.data;
        $(reData).each(function(i,d){
          var roleIds = [];
          var roleNames = [];
          $(d.roles).each(function(i,da){
            roleIds.push(da.id);
            roleNames.push(da.roleName);
          });
          d['roleId']= roleIds.join(',');
          d['roleName']= roleNames.join(',');
        });
        return {
          "count": res.data.total,
          "code": code, //解析接口状态
          "data": reData //解析数据列表
        }
      } else if (res.code == 401) {
        layer.alert("访问拒绝", { icon: 6 });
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
      { field: 'id', title: 'id',hide:true, minWidth: 100, align: "center" },
      { type: "checkbox", fixed: "left", width: 50 },

      { field: 'userName', title: '用户名', minWidth: 100, align: "center" },
      { field: 'realName', title: '姓名', align: 'center' },
      {
        field: 'email', title: '用户邮箱', minWidth: 200, align: 'center', templet: function (d) {
          return '<a class="layui-blue" href="mailto:' + d.email + '">' + d.email + '</a>';
        }
      },
      { field: 'sex', title: '性别', align: 'center',templet: function (d) {
          if(d.sex=="0") return  "男";
          if(d.sex=="1") return  "女";
          if(d.sex=="2") return  "保密";
          return "";
        }
        },
      {
        field: 'useStateName', title: '用户状态', align: 'center', templet: function (d) {
          return d.useState == "0" ? "正常使用" : "限制使用";
        }
      },
      { field: 'roleName', title: '角色', align: 'center' },
      { field: 'roleId', title: '角色',hide:true,  align: 'center'  },
      { title: '操作', minWidth: 175, templet: '#userListBar', fixed: "right", align: "center" }
    ]]
    , skin: 'sentsin' //表格风格
    , even: true
    , page: true //是否显示分页
    , limits: [10, 15, 20]
    , size : 'sm'
    , limit:15 //每页默认显示的数量
  });


  //搜索【此功能需要后台配合，所以暂时没有动态效果演示】
  $(".search_btn").on("click", function () {
    tableIns.reload({
      page: {
        curr: 1 //重新从第 1 页开始
      },
      where: getWhere()
    },'data')
  });

  //批量删除
  $(".reload").click(function () {
    form.val('example',{
      userName:'',
      realName:''
    })
  })


  //添加用户
  function addUser(edit) {
    var index = layui.layer.open({
      title: "添加用户",
      type: 2,
      content: "userAdd.html",
      area:['1366px','768px'],
      maxmin: true,
      shadeClose: true,
      success: function (layero, index) {
        var body = layui.layer.getChildFrame('body', index);
        if (edit) {
          body.find(".id").val(edit.id);  //登录名
          body.find(".username").val(edit.userName);  //登录名
          body.find(".email").val(edit.userEmail);  //邮箱
          body.find(".password").val(edit.password);  //密码
          body.find(".password1").val(edit.password1);  //密码确认
          body.find(".sex input[value=" + edit.sex + "]").prop("checked", "checked");  //性别
          body.find(".useState").val(edit.useState);    //用户状态
          form.render();
        }
        setTimeout(function () {
          layui.layer.tips('点击此处返回用户列表', '.layui-layer-setwin .layui-layer-close', {
            tips: 3
          });
        }, 500)
      }
    })
    //layui.layer.full(index);
    window.sessionStorage.setItem("index", index);
    //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
    $(window).on("resize", function () {
      layui.layer.full(window.sessionStorage.getItem("index"));
    })
  }

  function editUser(edit) {
    var index = layui.layer.open({
      title: "修改用户",
      type: 2,
      content: "userEdit.html",
      area:['1366px','768px'],
      maxmin: true,
      shadeClose: true,
      success: function (layero, index) {
        var body = layui.layer.getChildFrame('body', index);
        if (edit) {
          body.find(".id").val(edit.id);  //登录名
          body.find(".userName").val(edit.userName);  //登录名
          body.find(".realName").val(edit.realName);  //登录名
          body.find(".email").val(edit.email);  //邮箱
          body.find(".sex input[value=" + edit.sex + "]").prop("checked", "checked");  //性别
          body.find(".useState").val(edit.useState);    //用户状态
          form.render();
        }
        setTimeout(function () {
          layui.layer.tips('点击此处返回用户列表', '.layui-layer-setwin .layui-layer-close', {
            tips: 3
          });
        }, 500)
      }
    })
    //layui.layer.full(index);
    window.sessionStorage.setItem("index", index);
    //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
    $(window).on("resize", function () {
      layui.layer.full(window.sessionStorage.getItem("index"));
    })
  }

  $(".addNews_btn").click(function () {
    addUser();
  })

  function userRoleEdit(edit) {
    var index = layui.layer.open({
      title: edit.realName,
      type: 2,
      content: "userRole.html",
      area:['400px','500px'],
      maxmin: true,
      shadeClose: true,
      success: function (layero, index) {
        var body = layui.layer.getChildFrame('body', index);
        if (edit) {
          body.find(".userId").val(edit.id);
          body.find(".roleId").val(edit.roleId);
          form.render();
        }
        setTimeout(function () {
          layui.layer.tips('点击此处返回用户列表', '.layui-layer-setwin .layui-layer-close', {
            tips: 3
          });
        }, 500)
      }
    })
    //layui.layer.full(index);
    window.sessionStorage.setItem("index", index);
    //改变窗口大小时，重置弹窗的宽高，防止超出可视区域（如F12调出debug的操作）
    // $(window).on("resize", function () {
    //   layui.layer.full(window.sessionStorage.getItem("index"));
    // })
  }

  function getWhere(){
    var userName =$(".userName").val();
    var realName =$(".realName").val();
    var data =
        {
          requestData: {realName:realName,
            userName:userName
          }
        }
    return data;
  }

  //批量删除
  $(".delAll_btn").click(function () {
    var checkStatus = table.checkStatus('userListTable'),
      data = checkStatus.data,
      newsId = [];
    if (data.length > 0) {
      for (var i in data) {
        newsId.push(data[i].newsId);
      }
      layer.confirm('确定删除选中的用户？', { icon: 3, title: '提示信息' }, function (index) {
        // $.get("删除文章接口",{
        //     newsId : newsId  //将需要删除的newsId作为参数传入
        // },function(data){
        tableIns.reload();
        layer.close(index);
        // })
      })
    } else {
      layer.msg("请选择需要删除的用户");
    }
  })
  //列表操作
  table.on('tool(userList)', function (obj) {
    var layEvent = obj.event,
      data = obj.data;
    if (layEvent === 'edit') { //编辑
      editUser(data);
    } else if (layEvent === 'auth') { //启用禁用
      var _this = $(this)
      userRoleEdit(data);
    } else if (layEvent === 'del') { //删除
      layer.confirm('确定删除此用户及用户的权限？', { icon: 3, title: '提示信息' }, function (index) {
        httputil.post({
          url: common.authPath("/user/del_user_role"),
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
