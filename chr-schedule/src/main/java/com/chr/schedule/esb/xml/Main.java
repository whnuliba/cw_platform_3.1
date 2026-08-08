package com.chr.schedule.esb.xml;

public class Main {

    public static void main(String[] args) {
        EsbXmlConfigurationParser.execute(str);
    }

  static  String str = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
          "<esb type=\"111\">\n" +
          "  <ticket>\n" +
          "     12313212\n" +
          "  </ticket>\n" +
          "  <properties>\n" +
          "    <property key=\"cccc\">dddd</property>\n" +
          "\t<property key=\"ffff\">eeee</property>\n" +
          "  </properties>\n" +
          "  <receive protocol=\"http\">\n" +
          "     <tasks>\n" +
          "\t    <task id=\"cc-11\" output=\"false\" sqlType=\"sqlType\" arrArgKey=\"arrArgKey\" idType=\"123\" batch=\"false\" logDir=\"cc//\">\n" +
          "\t\t   <DBSql sqlType=\"sqlType\" tableName=\"tableName\">\n" +
          "\t\t     select * from DB where id=\"1231\"\n" +
          "\t\t   </DBSql>\n" +
          "\t\t   <arguments>\n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">\n" +
          "\t\t\t     <arrays>\n" +
          "\t\t\t\t    <array>111</array>\n" +
          "\t\t\t\t\t<array>222</array>\n" +
          "\t\t\t\t\t<array>333</array>\n" +
          "\t\t\t\t </arrays>\n" +
          "\t\t\t   </argument>  \n" +
          "\t\t   </arguments>\n" +
          "\t\t  <targetArguments>\n" +
          "\t\t\t   <targetArgument key=\"111\">2587</targetArgument>  \n" +
          "\t\t\t   <targetArgument key=\"222\">3434</targetArgument>  \n" +
          "\t\t\t   <targetArgument key=\"333\">\n" +
          "\t\t\t   <dictionaries>\n" +
          "\t\t\t      <dictionary key=\"333\">2341232 </dictionary>\n" +
          "\t\t\t\t  <dictionary key=\"33344\">2341232 </dictionary>\n" +
          "\t\t\t   </dictionaries>\n" +
          "\t\t\t    \n" +
          "\t\t\t   </targetArgument>  \n" +
          "\t\t  </targetArguments>\n" +
          "\t\t  <actuator>\n" +
          "\t\t     <dictionaries>\n" +
          "\t\t\t      <dictionary key=\"http\">\n" +
          "                     <dictionaries> \n" +
          "                         <dictionary key=\"123\">2321312</dictionary>\n" +
          "\t\t\t\t\t </dictionaries>\n" +
          "\t\t\t\t  </dictionary>\n" +
          "\t\t\t\t  <dictionary key=\"33344\">2341232 </dictionary>\n" +
          "\t\t\t   </dictionaries>\n" +
          "\t\t  </actuator>\n" +
          "\t\t  <datasource pool=\"true\" poolKey=\"key\" tableName=\"231\" database=\"qeqwe\">\n" +
          "\t\t    <url>123123</url>\n" +
          "\t\t\t<driver>12313</driver>\n" +
          "\t\t\t<user>123123</user>\n" +
          "\t\t\t<password>324535</password>\n" +
          "\t\t  </datasource>\n" +
          "\t\t  <http id=\"id\" isArray=\"false\" remoteUrl=\"remoteUrl\" async=\"true\" method=\"method\" timeout=\"2123\" arrayKey=\"qeqwe\">\n" +
          "\t\t     \t\t   <arguments>\n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">\n" +
          "\t\t\t     <arrays>\n" +
          "\t\t\t\t    <array>111</array>\n" +
          "\t\t\t\t\t<array>222</array>\n" +
          "\t\t\t\t\t<array>333</array>\n" +
          "\t\t\t\t </arrays>\n" +
          "\t\t\t   </argument>  \n" +
          "\t\t   </arguments>\n" +
          "\t\t   <headers>\n" +
          "\t\t    <header key=\"4r34\">32432</header>\n" +
          "\t\t   </headers>\n" +
          "\t\t  </http>\n" +
          "\t\t  \n" +
          "\t\t</task>\n" +
          "\t\t\n" +
          "\t\t    <task id=\"cc-22\" output=\"false\" sqlType=\"sqlType\" arrArgKey=\"arrArgKey\" idType=\"123\" batch=\"false\" logDir=\"cc//\">\n" +
          "\t\t   <DBSql sqlType=\"sqlType\" tableName=\"tableName\">\n" +
          "\t\t     select * from DB where id=\"1231\"\n" +
          "\t\t   </DBSql>\n" +
          "\t\t   <arguments>\n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">\n" +
          "\t\t\t     <arrays>\n" +
          "\t\t\t\t    <array>111</array>\n" +
          "\t\t\t\t\t<array>222</array>\n" +
          "\t\t\t\t\t<array>333</array>\n" +
          "\t\t\t\t </arrays>\n" +
          "\t\t\t   </argument>  \n" +
          "\t\t   </arguments>\n" +
          "\t\t  <targetArguments>\n" +
          "\t\t\t   <targetArgument key=\"111\">2587</targetArgument>  \n" +
          "\t\t\t   <targetArgument key=\"222\">3434</targetArgument>  \n" +
          "\t\t\t   <targetArgument key=\"333\">\n" +
          "\t\t\t   <dictionaries>\n" +
          "\t\t\t      <dictionary key=\"333\">2341232 </dictionary>\n" +
          "\t\t\t\t  <dictionary key=\"33344\">2341232 </dictionary>\n" +
          "\t\t\t   </dictionaries>\n" +
          "\t\t\t    \n" +
          "\t\t\t   </targetArgument>  \n" +
          "\t\t  </targetArguments>\n" +
          "\t\t  <actuator>\n" +
          "\t\t     <dictionaries>\n" +
          "\t\t\t      <dictionary key=\"rdb\">\n" +
          "                     <dictionaries> \n" +
          "                         <dictionary key=\"id\">iot1</dictionary>\n" +
          "\t\t\t\t\t\t <dictionary key=\"tran\" valueType=\"Boolean\">true</dictionary>\n" +
          "\t\t\t\t\t\t <dictionary key=\"enable\" valueType=\"Boolean\">true</dictionary>\n" +
          "\t\t\t\t\t\t <dictionary key=\"time\" valueType=\"Date\">2025-12-06 22:28:00</dictionary>\n" +
          "\t\t\t\t\t     <dictionary key=\"db_info\">\n" +
          "\t\t\t\t\t\t   <arrays>\n" +
          "\t\t\t\t\t\t     <array>  \n" +
          "\t\t\t\t\t\t\t    <dictionaries> \n" +
          "\t\t\t\t\t\t\t\t<dictionary key=\"batch\">true</dictionary>\n" +
          "\t\t\t\t\t\t\t\t\t<dictionary key=\"sql\">\n" +
          "\t\t\t\t\t\t\t\t\tNSERT INTO TEST_IOT_DATA (ID,CREATE_TIME  ,CREATE_USER,STATUS ,C1,C2 ,C3 ,C4) \n" +
          "\t\t\t\t\t\t\t\t\tVALUES (@{id}  ,@{createTime}  ,'IOT' ,@{status},@{c1}  ,@{c2},@{c3} ,@{c4})\n" +
          "\t\t\t\t\t\t\t\t\t</dictionary>\n" +
          "\t\t\t\t\t\t\t\t    <dictionary key=\"type\">W</dictionary>\n" +
          "\t\t\t\t\t\t\t\t    <dictionary key=\"batchArr\">@{_esb_request:iot}</dictionary>\n" +
          "\t\t\t\t\t\t\t        <dictionary key=\"params\">\n" +
          "\t\t\t\t\t\t\t\t     <dictionaries>  \n" +
          "                                       <dictionary key=\"c1\">@{c1}</dictionary>\n" +
          "                                       <dictionary key=\"c2\">@{c2}</dictionary>\n" +
          "                                       <dictionary key=\"c3\">@{c3}</dictionary>\n" +
          "                                       <dictionary key=\"c4\">@{c4}</dictionary>\n" +
          "                                       <dictionary key=\"status\">@{status}</dictionary>\n" +
          "\t\t\t\t\t\t\t\t\t </dictionaries> \t\t\t\t\t\t\t\t \n" +
          "\t\t\t\t\t\t\t\t </dictionary>\n" +
          "\t\t\t\t\t\t\t\t</dictionaries>\n" +
          "\t\t\t\t\t\t\t </array>\n" +
          "\t\t\t\t\t\t   </arrays>\n" +
          "\t\t\t\t\t\t </dictionary>\n" +
          "\t\t\t\t\t </dictionaries>\n" +
          "\t\t\t\t  </dictionary>\n" +
          "\t\t\t\t  <dictionary key=\"33344\">2341232 </dictionary>\n" +
          "\t\t\t   </dictionaries>\n" +
          "\t\t  </actuator>\n" +
          "\t\t  <datasource pool=\"true\" poolKey=\"key\" tableName=\"231\" database=\"qeqwe\">\n" +
          "\t\t    <url>123123</url>\n" +
          "\t\t\t<driver>12313</driver>\n" +
          "\t\t\t<user>123123</user>\n" +
          "\t\t\t<password>324535</password>\n" +
          "\t\t  </datasource>\n" +
          "\t\t  <http id=\"id\" isArray=\"false\" remoteUrl=\"remoteUrl\" async=\"true\" method=\"method\" timeout=\"2123\" arrayKey=\"qeqwe\">\n" +
          "\t\t     \t\t   <arguments>\n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">\n" +
          "\t\t\t     <arrays>\n" +
          "\t\t\t\t    <array>111</array>\n" +
          "\t\t\t\t\t<array>222</array>\n" +
          "\t\t\t\t\t<array>333</array>\n" +
          "\t\t\t\t </arrays>\n" +
          "\t\t\t   </argument>  \n" +
          "\t\t   </arguments>\n" +
          "\t\t   <headers>\n" +
          "\t\t    <header key=\"4r34\">32432</header>\n" +
          "\t\t   </headers>\n" +
          "\t\t  </http>\n" +
          "\t\t  \n" +
          "\t\t</task>\n" +
          "\t </tasks>\n" +
          "  </receive>\n" +
          "  <request remoteUrl=\"remoteUrl\" async=\"true\" method=\"method\" timeout=\"123\" original_args=\"true\">\n" +
          "  \t       <arguments>\n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">1111</argument>  \n" +
          "\t\t\t   <argument key=\"eee\">\n" +
          "\t\t\t     <arrays>\n" +
          "\t\t\t\t    <array>111</array>\n" +
          "\t\t\t\t\t<array>222</array>\n" +
          "\t\t\t\t\t<array>333</array>\n" +
          "\t\t\t\t </arrays>\n" +
          "\t\t\t   </argument>  \n" +
          "\t\t   </arguments>\n" +
          "\t\t <headers>\n" +
          "\t\t    <header key=\"4r34\">32432</header>\n" +
          "\t\t </headers>\n" +
          "  </request>\n" +
          "  <response receiveKey=\"receiveKey\" isExpression=\"true\">\n" +
          "    <result>\n" +
          "\t     <dictionaries>\n" +
          "\t\t\t      <dictionary key=\"http\">\n" +
          "                     <dictionaries> \n" +
          "                         <dictionary id=\"123\"></dictionary>\n" +
          "\t\t\t\t\t </dictionaries>\n" +
          "\t\t\t\t  </dictionary>\n" +
          "\t\t\t\t  <dictionary key=\"33344\">2341232 </dictionary>\n" +
          "\t\t\t   </dictionaries>\n" +
          "\t</result>\n" +
          "\t<errorResult>\n" +
          "\t  <arrays>\n" +
          "\t     <array>54345</array>\n" +
          "\t\t <array>232232</array>\n" +
          "\t  </arrays>\n" +
          "\t</errorResult>\n" +
          "  </response>\n" +
          "</esb>";
}
