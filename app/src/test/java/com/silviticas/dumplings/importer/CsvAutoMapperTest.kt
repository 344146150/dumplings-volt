package com.silviticas.dumplings.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CsvAutoMapperTest {

    @Test
    fun `表头按中英文各种叫法归一`() {
        assertEquals("name", CsvAutoMapper.canonicalKey("name"))
        assertEquals("name", CsvAutoMapper.canonicalKey(" 标题 "))
        assertEquals("name", CsvAutoMapper.canonicalKey("账户"))
        assertEquals("username", CsvAutoMapper.canonicalKey("UserName"))
        assertEquals("username", CsvAutoMapper.canonicalKey("用户名"))
        assertEquals("password", CsvAutoMapper.canonicalKey("PASSWORD"))
        assertEquals("password", CsvAutoMapper.canonicalKey("密码"))
        assertEquals("url", CsvAutoMapper.canonicalKey("login_uri"))
        assertEquals("url", CsvAutoMapper.canonicalKey("网址"))
        assertEquals("note", CsvAutoMapper.canonicalKey("备注"))
        assertEquals("platform", CsvAutoMapper.canonicalKey("类别"))
    }

    @Test
    fun `认不出的表头返回 null 而不是乱猜`() {
        assertNull(CsvAutoMapper.canonicalKey("分组"))
        assertNull(CsvAutoMapper.canonicalKey(""))
        assertNull(CsvAutoMapper.canonicalKey("col_7"))
    }

    @Test
    fun `带 BOM 和空格的表头也能认`() {
        assertEquals("name", CsvAutoMapper.canonicalKey("\uFEFFname"))
        assertEquals("username", CsvAutoMapper.canonicalKey(" user name "))
    }

    @Test
    fun `平台列取值映射到 provider key`() {
        assertEquals("qq", CsvAutoMapper.providerKey("QQ"))
        assertEquals("wechat", CsvAutoMapper.providerKey("微信"))
        assertEquals("netease", CsvAutoMapper.providerKey("网易"))
        assertEquals("netease", CsvAutoMapper.providerKey("163邮箱"))
        assertEquals("jd", CsvAutoMapper.providerKey("京东"))
        assertEquals("google", CsvAutoMapper.providerKey("Google"))
        assertEquals("github", CsvAutoMapper.providerKey("github"))
    }

    @Test
    fun `认不出的平台返回 null 账号仍按普通账户导入`() {
        assertNull(CsvAutoMapper.providerKey("公司内网"))
        assertNull(CsvAutoMapper.providerKey(""))
        assertNull(CsvAutoMapper.providerKey(null))
    }
}
