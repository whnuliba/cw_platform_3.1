package com.cw.data.component;


/**
 * @Author: wanghao
 * @Description: DataConstant
 * @Date: Create in 14:43 2024/6/14
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public interface DataConstant {


    /**
     *     deleteUri:'/cw-pms-app/pms_pro_material/deleteById',
     *     editUri:'/cw-pms-app/pms_pro_material/updateById',
     *     addUri:'/cw-pms-app/pms_pro_material/createBaseComponent',
     *     queryUri:'/cw-pms-app/pms_pro_material/queryPage',
     *     batchAddUri:'/cw-pms-app/pms-work-task/batchCreateBaseComponent',
     *     fileUpload:'/cw-pms-app/pms-work-task/uploadFile',
     *     fileDownload:'/cw-pms-app/pms-work-task/downloadFile',
     *     removeFile:'/cw-pms-app/pms-work-task/removeFile',
     */

    String [] funcMenu ={"query","delete","update","deleteById","updateById","createBaseComponent","queryPage","batchCreateBaseComponent","uploadFile","downloadFile","removeFile"};
    String [] funcMenuName ={"查询","删除","更新","ID删除","ID更新","增加","分页","批量增加","文件上传","文件下载","文件移除"};

    String relaxPadeViewTemplate = "{\"element\":[{\"component\":\"CwCtrlList\",\"id\":\"4FB5693557839541BD58DEE573E5F7BA\",\"subComponent\":[],\"styles\":{\"position\":\"relative\",\"left\":\"0px\",\"top\":\"0px\"},\"componentText\":\"\",\"handler\":{},\"elementCode\":\"\",\"fieldName\":\"CwCtrlList1\",\"tabPanels\":[],\"attribute\":{\"comPname\":\"CwCtrlList\",\"id\":\"4FB5693557839541BD58DEE573E5F7BA\",\"fieldName\":\"CwCtrlList1\",\"bizCode\":\"${bizCode}\"}}],\"handler\":\"\",\"panelStyle\":{}}";
    String jsonTableTemplate = "{\n" +
            "  page:{\n" +
            "    showPage:true,\n" +
            "    listQuery: {\n" +
            "      current: 1,\n" +
            "      pageSize: 15\n" +
            "    }\n" +
            "  },\n" +
            "  url:{\n" +
            "    ${url}\n" +
            "  },\n" +
            "  customToolBar:{\n" +
            "    show:true,\n" +
            "    showFilter:true,\n" +
            "    showSelectField:true,\n" +
            "    showExport:true,\n" +
            "    columnSelectFilter:true,\n" +
            "    showUpload:true,\n" +
            "    btnStyles:{\n" +
            "      float:'left'\n" +
            "    },\n" +
            "    buttons:[\n" +
            "      {text:'查询',icon:'el-icon-search',permCode:'pms_pro_material_query',background:'',size:'mini',hideText:true,callback:function(e,self){\n" +
            "        self.fieldFormQuery()\n" +
            "      },\n" +
            "      style:{\n" +
            "      }\n" +
            "      },\n" +
            "      {text:'重置',icon:'el-icon-refresh-left',permCode:'',background:'',hideText:true,size:'mini',callback:function(e,self){\n" +
            "        self.reset()\n" +
            "      }},\n" +
            "      {text:'增加',icon:'el-icon-plus',permCode:'pms_pro_material_add',background:'',size:'mini',hideText:true,callback:function(e,self){\n" +
            "        self.add()\n" +
            "      }},\n" +
            "      {text:'编辑',icon:'el-icon-edit',permCode:'pms_pro_material_edit',background:'',size:'mini',hideText:true,callback:function(e,self){\n" +
            "        self.edit(self.boxSelectValue[0])\n" +
            "      }},\n" +
            "      {text:'删除',icon:'el-icon-delete',permCode:'',background:'',size:'mini',hideText:true,callback:function(e,self){\n" +
            "        self.handleDelete(self.boxSelectValue[0])\n" +
            "      }},\n" +
            "    ]\n" +
            "  },\n" +
            "  cols: [\n" +
            "    ${columns}\n" +
            "  ],\n" +
            "\n" +
            "  toolColumns:[\n" +
            "    {field: 'OPER', title: '操作', width: 100, align: \"center\", queryType: 'input', set: false, require: true, query: false, hide: false,showFilter:false,showField:false,\n" +
            "      buttons:[\n" +
            "        {text:'删除',icon:'el-icon-delete',background:'',permCode:'pms_pro_material_delete',size:'mini',callback: function(e,self,row,selected){ self.handleDelete(row)}}\n" +
            "      ]\n" +
            "    }\n" +
            "  ],\n" +
            "  formConfig: {\n" +
            "    inline: true,\n" +
            "    fileLimit: 1,\n" +
            "    fileSizeLimit: 10, //MB,\n" +
            "    file_row_record:'ID',\n" +
            "    file_row_index_only:'ID'\n" +
            "  },\n" +
            "}\n";
}
