package com.exam.test;

import com.exam.config.MybatisConfig;
import com.exam.entity.Question;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.apache.ibatis.session.SqlSession;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;

public class TestQuestion {

    //54384
    Integer courseID = 88314;
    String courseName = "脚本语言和互动网页设计";
    @Test
    public void test() throws IOException {

        /**
         *         list.add(new BasicNameValuePair("req", login.getPar()));
         *         UrlEncodedFormEntity urlEncodedFormEntity = new UrlEncodedFormEntity(list,TestConfig.charSet);
         *         post.setEntity(urlEncodedFormEntity);
         */

        String url = "https://learn.open.com.cn/StudentCenter/MyWork/GetExerciseByCourseId?bust=1692933357021&courseid="+courseID+"&categorylist=6d4904f6-e1bb-4049-90f4-464b7edf919b&_=1676894517445";
        String cookie = "TINGYUN_DATA=%7B%22id%22%3A%22Bh2WiTd4XZM%23zLIhrn3IqQk%22%2C%22n%22%3A%22WebAction%2FMVC%2FMyWork%252FExercise%22%2C%22tid%22%3A%2230b4ffa77733fb131a042%22%2C%22q%22%3A0%2C%22a%22%3A4%7D; TINGYUN_DATA=%7B%22id%22%3A%22Bh2WiTd4XZM%23ykRHi6IkJhc%22%2C%22n%22%3A%22WebAction%2FMVC%2FNavigation%252FIndex%22%2C%22tid%22%3A%222e58fd3c7733fab8ce42f%22%2C%22q%22%3A0%2C%22a%22%3A50%7D; c=cF5HIeLQ-1646530636168-8bc1ed6254588-1230000045; _fmdata=WL0GTxF2PGYmhpEcaVwp8nyZt5jpvml8kClQmJaRfrc1xn68N3bsBaGn29GJpi1K2Oy2ddKzZSXyhPUm5PTKT96t2Hqt%2F9SDWlRT%2FDUwHAk%3D; _xid=acX3BqfLOMf1j9Rj09vyBEf4bsrzG78aABjY5iQLt0U%3D; sensorsdata2015jssdkcross=%7B%22distinct_id%22%3A%22liyahui9607%22%2C%22first_id%22%3A%2217b866e7c99418-06d35a7ec7abcd-35607403-1296000-17b866e7c9a998%22%2C%22props%22%3A%7B%22%24latest_traffic_source_type%22%3A%22%E8%87%AA%E7%84%B6%E6%90%9C%E7%B4%A2%E6%B5%81%E9%87%8F%22%2C%22%24latest_search_keyword%22%3A%22%E6%9C%AA%E5%8F%96%E5%88%B0%E5%80%BC%22%2C%22%24latest_referrer%22%3A%22https%3A%2F%2Fwww.baidu.com%2Flink%22%7D%2C%22%24device_id%22%3A%2217b866e7c99418-06d35a7ec7abcd-35607403-1296000-17b866e7c9a998%22%7D; Hm_lvt_686401bd1a1f7184252b460af0f4337e=1691744555,1691977388,1692788535,1692931841; ASP.NET_SessionId=pcfvk1v0wnwrw0ijvsunj4dd; Hm_lpvt_686401bd1a1f7184252b460af0f4337e=1692933266";
        HttpGet get = new HttpGet(url);
        get.setHeader("Cookie",cookie);
        get.setHeader("sec-ch-ua-platform","macOS");
        HttpClient httpClient = new DefaultHttpClient();
        HttpResponse response = httpClient.execute(get);
        String s = EntityUtils.toString(response.getEntity(), "utf-8");

        JSONObject jsonObject = new JSONObject(s);
        JSONObject data = jsonObject.getJSONObject("data");
        System.out.println(data);
        JSONArray sections = data.getJSONArray("Sections");
        List<Question> questionList = new ArrayList<>();
        for (int i = 0; i < sections.length(); i++) {
            JSONObject o = sections.getJSONObject(i);
            JSONArray item = o.getJSONArray("Item");
            for (int j = 0; j < item.length(); j++) {
                Question question = new Question();
                question.setCourseId(courseID.toString());
                question.setCourseName(courseName);
                question.setQuestionId(item.getString(j));
                questionList.add(question);
            }

            System.out.println(questionList);
        }
        if (questionList.size() >0){
            test2(questionList);
        }
    }


    @Test
    public void test2(List<Question> stringList){
        SqlSession sqlSession = MybatisConfig.getSqlSession();
        try {
            int insertQuestionId = sqlSession.insert("insertQuestionId", stringList);
            sqlSession.commit();
            System.out.println(insertQuestionId);
        }catch (Exception e){
            sqlSession.rollback();
        }finally {
            MybatisConfig.closeSqlSession(sqlSession);
        }
    }

    @Test
    public void test3() throws IOException {
        SqlSession sqlSession = MybatisConfig.getSqlSession();

    try {
        Integer o = sqlSession.selectOne("selectCourse",courseID);
        int min = 0;
        int max = 10;
        for (int c = 0; c < ((o/10)+1); c++) {
            if ((c) == (o/10)){
                max = (o%10);
                System.out.println("max"+max);
            }
            Map<String,Integer> map = new HashMap<>();
            map.put("courseId",courseID);
            map.put("min",min);
            map.put("max",max);

            List<Question> questions = sqlSession.selectList("selectQuestionId",map);
            String [] ques = new String[questions.size()];
            for (int i = 0; i < questions.size(); i++) {
                ques[i] = questions.get(i).getQuestionId();
            }
            JSONArray jsonArray = new JSONArray(ques);
            String encode = URLEncoder.encode(jsonArray.toString(), "UTF-8");
            String url = "https://learn.open.com.cn/StudentCenter/MyWork/GetListQuestionDetail?bust=1692933357021&courseid="+courseID+"&questionIds="+ encode +"&_=1692933357021";
            HttpGet get = new HttpGet(url);
            String cookie = "TINGYUN_DATA=%7B%22id%22%3A%22Bh2WiTd4XZM%23zLIhrn3IqQk%22%2C%22n%22%3A%22WebAction%2FMVC%2FMyWork%252FExercise%22%2C%22tid%22%3A%2230b4ffa77733fb131a042%22%2C%22q%22%3A0%2C%22a%22%3A4%7D; TINGYUN_DATA=%7B%22id%22%3A%22Bh2WiTd4XZM%23ykRHi6IkJhc%22%2C%22n%22%3A%22WebAction%2FMVC%2FNavigation%252FIndex%22%2C%22tid%22%3A%222e58fd3c7733fab8ce42f%22%2C%22q%22%3A0%2C%22a%22%3A50%7D; c=cF5HIeLQ-1646530636168-8bc1ed6254588-1230000045; _fmdata=WL0GTxF2PGYmhpEcaVwp8nyZt5jpvml8kClQmJaRfrc1xn68N3bsBaGn29GJpi1K2Oy2ddKzZSXyhPUm5PTKT96t2Hqt%2F9SDWlRT%2FDUwHAk%3D; _xid=acX3BqfLOMf1j9Rj09vyBEf4bsrzG78aABjY5iQLt0U%3D; sensorsdata2015jssdkcross=%7B%22distinct_id%22%3A%22liyahui9607%22%2C%22first_id%22%3A%2217b866e7c99418-06d35a7ec7abcd-35607403-1296000-17b866e7c9a998%22%2C%22props%22%3A%7B%22%24latest_traffic_source_type%22%3A%22%E8%87%AA%E7%84%B6%E6%90%9C%E7%B4%A2%E6%B5%81%E9%87%8F%22%2C%22%24latest_search_keyword%22%3A%22%E6%9C%AA%E5%8F%96%E5%88%B0%E5%80%BC%22%2C%22%24latest_referrer%22%3A%22https%3A%2F%2Fwww.baidu.com%2Flink%22%7D%2C%22%24device_id%22%3A%2217b866e7c99418-06d35a7ec7abcd-35607403-1296000-17b866e7c9a998%22%7D; Hm_lvt_686401bd1a1f7184252b460af0f4337e=1691744555,1691977388,1692788535,1692931841; ASP.NET_SessionId=pcfvk1v0wnwrw0ijvsunj4dd; Hm_lpvt_686401bd1a1f7184252b460af0f4337e=1692933266";
            get.setHeader("Cookie",cookie);
            get.setHeader("sec-ch-ua-platform","macOS");
            HttpClient httpClient = new DefaultHttpClient();
            HttpResponse response = httpClient.execute(get);
            String s = EntityUtils.toString(response.getEntity(), "utf-8");
            JSONObject jsonObject = new JSONObject(s);
            List<Question> questionList = new ArrayList<>();
            JSONArray data = jsonObject.getJSONArray("data");
            for (int i = 0; i < data.length(); i++) {
                JSONObject jsonObject1 = data.getJSONObject(i);
                Question question = new Question();
                String i2 = jsonObject1.getString("I2");
                JSONArray i6 = jsonObject1.getJSONArray("I6");
                JSONArray i7 = jsonObject1.getJSONArray("I7");

                question.setOptions(i6.toString());
                question.setAnswer(i7.toString());
                question.setQuestionTitle(i2);
                question.setCourseId(courseID.toString());
                question.setCourseName(courseName);
                questionList.add(question);
            }
            sqlSession.insert("insertQuestion",questionList);
            sqlSession.commit();
            min += 10;
            Thread.sleep(1000);
        }

    }catch (Exception e){
        sqlSession.rollback();
        e.printStackTrace();
    }finally {
        MybatisConfig.closeSqlSession(sqlSession);
    }

    }

    @Test
    public void test4(){
        SqlSession sqlSession = MybatisConfig.getSqlSession();
        Integer courseID = 160782;
        Integer o = sqlSession.selectOne("selectCourse",courseID);
        System.out.println(o);
    }


}
