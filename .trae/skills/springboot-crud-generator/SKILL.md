---
name: "springboot-crud-generator"
description: "用于快速生成SpringBoot 3.3.x版本的CRUD接口，包含实体类、mapper接口、service层、controller层，适配MySQL数据库、MyBatis-Plus、Lombok，遵循阿里巴巴Java编码规范，接口包含分页查询、新增、修改、删除，生成后自带中文注释，可直接运行。当用户需要快速创建SpringBoot CRUD接口时调用。"
---

# SpringBoot CRUD接口生成器

## 功能介绍

本技能用于快速生成SpringBoot 3.3.x版本的CRUD接口，包含以下组件：

- **实体类**：包含基本字段和MySQL表映射
- **Mapper接口**：基于MyBatis-Plus的CRUD操作
- **Service层**：包含业务逻辑和分页查询
- **Controller层**：RESTful接口，包含分页查询、新增、修改、删除

## 技术栈

- SpringBoot 3.3.x
- MySQL数据库
- MyBatis-Plus
- Lombok
- 阿里巴巴Java编码规范

## 使用方法

### 输入格式

当调用此技能时，请提供以下信息：

1. **模块名称**：如 `user`、`product` 等
2. **实体名称**：如 `User`、`Product` 等
3. **表名**：如 `sys_user`、`product_info` 等
4. **字段列表**：包含字段名、类型、注释，格式如下：
   ```
   id:Long:主键
   name:String:姓名
   age:Integer:年龄
   ```

### 示例输入

```
模块名称：user
实体名称：User
表名：sys_user
字段列表：
id:Long:主键
username:String:用户名
password:String:密码
nickname:String:昵称
email:String:邮箱
createTime:LocalDateTime:创建时间
updateTime:LocalDateTime:更新时间
```

### 生成文件结构

生成的文件结构如下：

```
src/main/java/com/example/[模块名]/entity/[实体名].java
src/main/java/com/example/[模块名]/mapper/[实体名]Mapper.java
src/main/java/com/example/[模块名]/service/[实体名]Service.java
src/main/java/com/example/[模块名]/service/impl/[实体名]ServiceImpl.java
src/main/java/com/example/[模块名]/controller/[实体名]Controller.java
```

## 生成规则

1. **实体类**：
   - 使用Lombok注解（@Data、@TableName、@TableId等）
   - 包含字段注释
   - 实现序列化接口

2. **Mapper接口**：
   - 继承BaseMapper
   - 支持基本CRUD操作

3. **Service层**：
   - 包含分页查询方法
   - 支持新增、修改、删除操作

4. **Controller层**：
   - RESTful风格接口
   - 包含分页查询（/list）、新增（/add）、修改（/update）、删除（/delete）
   - 返回统一的响应格式

## 注意事项

1. 确保项目中已添加必要的依赖：
   - spring-boot-starter-web
   - mybatis-plus-boot-starter
   - mysql-connector-j
   - lombok

2. 生成的代码遵循阿里巴巴Java编码规范，包含完整的中文注释。

3. 生成的接口可直接运行，无需额外配置。