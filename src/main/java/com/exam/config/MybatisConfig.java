package com.exam.config;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;
import java.io.Reader;

public class MybatisConfig {

    //创建sqlSessionFactory对象，设置静态是因为类加载是静态代码块和静态变量都会进行加载
    private static SqlSessionFactory sqlSessionFactory = null;
    //利用静态代码块来来实例化sqlSessionFactory对象
    static {
        Reader reader = null;

        try {
            reader = Resources.getResourceAsReader("mybatis-config.xml");
            sqlSessionFactory = new SqlSessionFactoryBuilder().build(reader);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static SqlSession getSqlSession(){
        //默认设置为true，自动提交事务
        //如果需要手动提交事务，需要改为false
        return sqlSessionFactory.openSession(false);
    }

    public static void closeSqlSession(SqlSession sqlSession){
        if (sqlSession != null){
            sqlSession.close();
        }
    }
}
