# 会议室管理系统 (Meeting Room Manager)

## How to Run

### 关于 MySQL 版本说明

> ⚠️ **注意：** 题目要求使用 MySQL 5.7，但 Docker 环境中使用了 MySQL 8.0。
> 
> **原因：** MySQL 5.7 官方 Docker 镜像不支持 ARM64 架构（如 Apple M1/M2/M3 芯片的 Mac），运行时会报错：
> ```
> no matching manifest for linux/arm64/v8 in the manifest list entries
> ```
> 
> **解决方案：**
> - Docker 环境：使用 MySQL 8.0（兼容 ARM64 和 X86）
> - 本地开发/生产环境：可正常使用 MySQL 5.7
> 
> MySQL 8.0 完全向下兼容 MySQL 5.7 的 SQL 语法，本项目代码无需任何修改即可在两个版本间切换。

### Docker 启动（推荐）

```bash
# 构建并启动所有服务
docker compose up --build -d

# 查看服务状态
docker compose ps

# 查看日志
docker compose logs -f

# 停止服务
docker compose down

# 停止并删除数据卷
docker compose down -v
```

启动后访问：http://localhost:8081

### 本地启动

**前置条件：**
- JDK 8
- Maven 3.x
- MySQL 5.7
- Tomcat 9.x

**步骤：**

1. 创建数据库并导入数据：
```bash
mysql -u root -p < database/init.sql
```

2. 修改数据库连接配置（如需要）：
编辑 `backend/src/main/java/dao/BaseDao.java` 中的数据库连接信息

3. 编译打包：
```bash
cd backend
mvn clean package
```

4. 部署到 Tomcat：
将 `backend/target/MeetingRoomManager.war` 复制到 Tomcat 的 `webapps` 目录

5. 启动 Tomcat 并访问：http://localhost:8080/MeetingRoomManager

---

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| Backend (Tomcat) | 8081 | 会议室管理系统 Web 应用 |
| MySQL | 3400 | 数据库服务 |

---

## 测试账号

本系统无需登录，直接访问即可使用全部功能。

---

## 题目内容

题目：会议室管理系统 一、语言和环境 A、实现语言 Java B、环境要求 IDEA、JDK 8、Tomcat9.*、MySQL 5.7、jQuery-1.12.4 二、功能要求 使用 JSP + Servlet + JavaBean 实现会议室管理系统，MySQL5.7 作为后台数据库，该系统包括查看所有的会议室信息、添加会议室信息、删除会议室信息三大功能，具体要求如下：打开会议室管理系统首页，显示全部的会议室信息，会议室状态包括：已预约、使用中、空闲中三种状态。数据显示按照会议室容纳人数降序排列，所有会议室信息隔行变色，如图所示 
点击“添加”按钮，进入添加会议室页面 
点击“新增”按钮，进行添加会议室信息操作时，使用 jQuery 对各输入项进行验证。验证内容包括会议室名称、会议室容纳人数、会议室所属部门非空验证；其中会议室容纳人数必须是大于 0 的数字，否则给出提示 
正确填写信息后，点击“新增”按钮可以将会议室信息添加到数据库中，并且给出相关提示 
点击“确定”后，跳转到会议室信息列表页面，显示相关会议室信息列表。如果添加会议室信息失败，同样给出添加失败的提示，并跳转到添加会议室信息页面，重新添加会议室信息。 
在“会议室信息列表”页面中，当用户点击某一条会议室信息对应的“删除”按钮时，首先弹出信息提示框确认是否删除， 
当用户点击“确定”后，实现会议室信息删除操作，要求使用 Ajax 异步请求后台的Servlet方法进行删除，最后给出删除成功或者失败的信息提示。 
数据库设计 
1、建立数据表 meetingRoom，创建主键、设置约束并设置主键自增，添加测试数据（至少 4 条） 
2、使用 IDEA 创建 Web 项目 MeetingRoomManager，导入数据库驱动包，在源文件夹中创建 4 个包：entity 包用于存放实体类，dao 包用于存放数据访问类，service 
10 北大青鸟研究院出品包用于存放业务逻辑处理类，servlet 包用于存放 Servlet 类3、创建实体类 MeetingRoom.java 
A、参考 meetingRoom 表编写属性 
B、编写各属性的 getter/setter 方法 
4、 创建 DAO 基类：BaseDao.java 
包含基本数据库资源的获取、释放操作。注意释放资源时的先后顺序及异常处理5、创建 DAO 类：MeetingRoomDao.java 
A、编写查询方法，查询所有会议室信息，查询结果按会议室数量降序排列B、编写添加方法，将新的会议室信息保存到数据库 
C、编写删除方法，将指定会议室信息从数据库中删除 
6、创建 Service 类：MeetingRoomService.java 
A、编写查询方法，调用 DAO 类，查询所有会议室信息，查询结果会议室数量降序排列 
B、编写添加方法，调用 DAO 类，将新的会议室息保存到数据库C、编写删除方法，调用 DAO 类，将指定会议室信息从数据库中删除7、创建会议室信息列表页面 
A、按照图-1 所示进行页面设计，并使用 CSS 进行美化（标题，表格表头加粗，隔行变色等） 
B、点击“添加”按钮，正确跳转至添加会议室信息页面，如图-2 所示C、点击“删除”按钮，正确给出提示信息框，若确认删除则使用Ajax 异步请求后台Servlet 进行删除，并正确处理响应结果。 
8、创建查询所有会议室信息的 Servlet 
调用 Service 类的方法，正确查询出所有会议室信息并跳转到会议室信息列表页面9、创建添加会议室信息页面： 
9、创建添加会议室信息页面： 
A、按照图-2 进行页面设计 
B、添加会议室信息之前要通过 jQuery 对各项信息进行非空验证，会议室数量非负整数进行验证，并弹出相应的操作提示， 
10、创建添加会议室信息的 Servlet 
A、获取在添加会议室信息页面提交的会议室信息 
B、调用 Service 类的方法将会议室信息保存到数据库中 
C、保存成功后跳转至会议室信息列表页面 
11、创建删除会议室信息的 Servlet 
A、获得要删除会议室信息的编号 
B、调用 Service 类的方法，修改删除信息 
C、根据删除操作的结果给出相应的信息提示并返回响应12、调试运行成功后导出 SQL 语句，其中包括创建表结构、创建主键并设置主键自增、插入测试数据的 SQL 语句，以 SQL 文件格式与代码文件一同提交。没有数据库文件或以其它文件类型提交，数据库项不得分。以非 MySQL 数据库完成数据库功能，数据库项不得分13、相关业务操作必须通过 Service 实现，若通过 JSP 页面或Servlet 直接调用DAO实现业务操作，则 Service 项不得分 
14、JSP 页参数的获取控制，必须通过 Servlet 进行实现，若通过JSP 直接处理页面请求，则 Servlet 项不得分

### 题目：会议室管理系统

#### 一、语言和环境

- **实现语言：** Java
- **环境要求：** IDEA、JDK 8、Tomcat 9.x、MySQL 5.7、jQuery-1.12.4

#### 二、功能要求

使用 JSP + Servlet + JavaBean 实现会议室管理系统，MySQL 5.7 作为后台数据库，该系统包括以下功能：

1. **查看所有会议室信息**
   - 打开首页显示全部会议室信息
   - 会议室状态包括：已预约、使用中、空闲中
   - 数据按会议室容纳人数降序排列
   - 所有会议室信息隔行变色

2. **添加会议室信息**
   - 点击"添加"按钮进入添加页面
   - 使用 jQuery 对各输入项进行验证
   - 验证内容：会议室名称、容纳人数、所属部门非空
   - 容纳人数必须是大于 0 的数字
   - 添加成功/失败给出相应提示

3. **删除会议室信息**
   - 点击"删除"按钮弹出确认提示框
   - 使用 Ajax 异步请求后台 Servlet 进行删除
   - 删除成功/失败给出相应提示

#### 三、项目结构

```
MeetingRoomManager/
├── backend/
│   ├── src/main/java/
│   │   ├── entity/          # 实体类
│   │   │   └── MeetingRoom.java
│   │   ├── dao/             # 数据访问层
│   │   │   ├── BaseDao.java
│   │   │   └── MeetingRoomDao.java
│   │   ├── service/         # 业务逻辑层
│   │   │   └── MeetingRoomService.java
│   │   ├── servlet/         # 控制层
│   │   │   ├── ListServlet.java
│   │   │   ├── AddServlet.java
│   │   │   └── DeleteServlet.java
│   │   └── filter/          # 过滤器
│   │       └── CharacterEncodingFilter.java
│   ├── src/main/webapp/
│   │   ├── WEB-INF/web.xml
│   │   ├── js/jquery-1.12.4.min.js
│   │   ├── index.jsp
│   │   ├── list.jsp
│   │   ├── add.jsp
│   │   └── result.jsp
│   ├── pom.xml
│   └── Dockerfile
├── database/
│   └── init.sql             # 数据库初始化脚本
├── docker compose.yml
├── .gitignore
└── README.md
```

#### 四、数据库设计

**表名：** meetingRoom

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT | 主键，自增 |
| name | VARCHAR(100) | 会议室名称 |
| capacity | INT | 容纳人数 |
| department | VARCHAR(100) | 所属部门 |
| status | INT | 状态：0-空闲中，1-已预约，2-使用中 |

---

## 技术栈

- **后端：** JSP + Servlet + JavaBean (JDK 8)
- **前端：** HTML + CSS + jQuery 1.12.4
- **数据库：** MySQL 5.7
- **服务器：** Tomcat 9.x
- **构建工具：** Maven
- **容器化：** Docker + Docker Compose

---

## API 接口说明

### 1. 查询所有会议室信息

**接口地址：** `GET /list`

**功能描述：** 获取所有会议室信息，按容纳人数降序排列

**请求参数：** 无

**响应数据：** 跳转到 `list.jsp` 页面，页面中包含会议室列表数据

**会议室状态说明：**
- `0` - 空闲中
- `1` - 已预约  
- `2` - 使用中

---

### 2. 添加会议室信息

**接口地址：** `POST /add`

**功能描述：** 添加新的会议室信息

**请求参数：**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | String | 是 | 会议室名称 |
| capacity | Integer | 是 | 容纳人数（必须大于0） |
| department | String | 是 | 所属部门 |
| status | Integer | 是 | 会议室状态（0-2） |

**响应数据：** 跳转到结果页面，显示添加成功或失败信息

**前端验证规则：**
- 会议室名称：非空验证
- 容纳人数：非空验证 + 必须是大于0的整数
- 所属部门：非空验证

---

### 3. 删除会议室信息

**接口地址：** `POST /delete`

**功能描述：** 删除指定的会议室信息（Ajax异步请求）

**请求参数：**
| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Integer | 是 | 会议室ID |

**响应数据：**
```json
{
    "success": true,    // 删除是否成功
    "message": "删除成功" // 提示信息
}
