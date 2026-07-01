package com.dudu.powerbank.protocol;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.dudu.powerbank.protocol.iot.OnlineStatus;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

import java.util.Date;

/**
 * Unit test for simple App.
 */
public class AppTest 
    extends TestCase
{
    /**
     * Create the test case
     *
     * @param testName name of the test case
     */
    public AppTest( String testName )
    {
        super( testName );
    }

    /**
     * @return the suite of tests being tested
     */
    public static Test suite()
    {
        return new TestSuite( AppTest.class );
    }

    /**
     * Rigourous Test :-)
     */
    public void testApp()
    {
        System.out.println(DateUtil.format(new Date(), "yyyyMMdd"));
        System.out.println((DateTime.now().toString()));
        assertTrue( true );
    }

    public void test1(){
        // OnlineStatus s = OnlineStatus.valueOf("aaa");

        String logMsg = String.format("%s/%s %s%%s%s", 1,2,3,4);
        System.out.println(logMsg);
    }

}
