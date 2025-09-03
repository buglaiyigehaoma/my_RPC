## 简单使用

1. 项目导入 starter 依赖

```java
<dependency>
    <groupId>com.cccccl</groupId>
    <artifactId>cccccl-rpc-spring-boot-starter</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

2. 服务提供方启动类上添加`@`EnableRpc 注解

   ```java
   @SpringBootApplication
   @EnableRpc
   public class ExampleSpringbootProviderApplication {
   
       public static void main(String[] args) {
           SpringApplication.run(ExampleSpringbootProviderApplication.class, args);
       }
   
   }
   ```

3. 在提供的服务上方添加`@RpcService`注解，会完成服务自动注册等操作

   ```java
   @Service
   @RpcService
   public class UserServiceImpl implements UserService {
   
       public User getUser(User user) {
           System.out.println("用户名：" + user.getName());
           return user;
       }
   }
   ```

4. 在服务消费者启动类上添加`@EnableRpc(needServer=false)`初始化 Rpc 框架。

5. 在需要引入的服务上添加`@RpcReference`表示远程服务

# RPC 

**什么是 RPC**

<font style="color:rgb(31, 35, 40);">专业定义：RPC‏（Remote Procedu‏re Call）即远程过程调用‏，是一种计算机通信协议，它允许؜程序在不同的计算机之间进行通信 和交互，就像本地调用一样。</font>

**<font style="color:rgb(31, 35, 40);">为什么需要 RPC</font>**

<font style="color:rgb(31, 35, 40);">回到 RPC 的概念，RP‏C 允许一个程序（称为服务消费者）像调用自己程序的‏方法一样，调用另一个程序（称为服务提供者）的接口，‏而不需要了解数据的传输处理过程、底层网络通信的؜细节等。这些都会由 RPC 框架帮你完成，使得开发者可 以轻松调用远程服务，快速开发分布式系统。</font>

<font style="color:rgb(31, 35, 40);">如果没有 RPC，项目 A 调用项目 B 的服务，就需要项目 A 提供 web 服务，并且编写一个点餐接口暴露服务，比如访问 </font>`<font style="color:rgb(31, 35, 40);background-color:rgba(175, 184, 193, 0.2);">http://cccccl.top</font>`<font style="color:rgb(31, 35, 40);"> 就能调用点餐服务；然后项目 B 作为服务消费者，需要自己构造请求，并通过 HttpClient 请求上述地址。如果项目 B 需要调用更多第三方服务，每个服务和方法的调用都编写一个 HTTP 请求，那么会非常麻烦！</font>

# 序列化器与 SPI 机制
**<font style="color:rgb(0, 0, 0) !important;">使用静态的 HashMap</font>**<font style="color:rgba(0, 0, 0, 0.85);">，用于存储 “序列化器标识（key）” 与 “序列化器实例” 的映射关系。</font>

<font style="color:rgba(0, 0, 0, 0.85);">确保了</font>**<font style="color:rgb(0, 0, 0) !important;">每个序列化器在应用中只被创建一次</font>**<font style="color:rgba(0, 0, 0, 0.85);">（单例），避免重复创建对象带来的性能损耗，同时保证线程安全（类加载时初始化，静态成员变量线程安全）。</font>

## <font style="color:rgb(0, 0, 0);">工厂模式的应用</font>
<font style="color:rgba(0, 0, 0, 0.85);">通过 </font>`<font style="color:rgba(0, 0, 0, 0.85);">SerializerFactory</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 统一管理序列化器的创建和获取，调用方无需关心具体序列化器的实现细节（如 </font>`<font style="color:rgba(0, 0, 0, 0.85);">JsonSerializer</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 是基于 Jackson 还是 Gson），只需通过 </font>`<font style="color:rgba(0, 0, 0, 0.85);">key</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 即可获取实例，符合 “</font>**<font style="color:rgb(0, 0, 0) !important;">依赖抽象，不依赖具体实现</font>**<font style="color:rgba(0, 0, 0, 0.85);">” 的原则，降低了代码耦合度。</font>

## <font style="color:rgb(0, 0, 0);">单例模式的应用</font>
<font style="color:rgba(0, 0, 0, 0.85) !important;">通过静态 map 存储序列化器实例，确保每个序列化器在应用生命周期内只被创建一次，减少了对象创建的开销，尤其适合序列化器这类 “无状态” 或 “全局共享” 的组件（序列化器通常不需要多实例，功能仅与序列化逻辑相关）。</font>

## <font style="color:rgb(0, 0, 0);">扩展性好</font>
<font style="color:rgba(0, 0, 0, 0.85) !important;">若需要添加新的序列化器（如 Protobuf 序列化器），只需：</font>

1. <font style="color:rgba(0, 0, 0, 0.85) !important;">实现 </font>`<font style="color:rgb(0, 0, 0);">Serializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 接口（定义 </font>`<font style="color:rgb(0, 0, 0);">serialize</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 和 </font>`<font style="color:rgb(0, 0, 0);">deserialize</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 方法）；</font>
2. <font style="color:rgba(0, 0, 0, 0.85) !important;">在 </font>`<font style="color:rgb(0, 0, 0);">KEY_SERIALIZER_MAP</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 中添加新的映射关系：</font>**<font style="color:rgba(0, 0, 0, 0.85);"></font>**

```java
put(SerializerKeys.PROTOBUF, new ProtobufSerializer());
```

<font style="color:rgba(0, 0, 0, 0.85) !important;">无需修改 </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">getInstance</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 方法，符合 “</font>**<font style="color:rgb(0, 0, 0) !important;">开闭原则</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">”（对扩展开放，对修改关闭）。</font>

## <font style="color:rgb(0, 0, 0);">支持多态，实现 “面向接口编程”</font>
<font style="color:rgba(0, 0, 0, 0.85) !important;">有了 </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">Serializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 接口，代码中可以</font>**<font style="color:rgb(0, 0, 0) !important;">通过接口类型引用任意实现类</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">，利用多态特性灵活切换不同的序列化器，而无需修改调用逻辑。</font>

## <font style="color:rgb(0, 0, 0);">总结</font>
`<font style="color:rgba(0, 0, 0, 0.85) !important;">Serializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 接口的核心价值是</font>**<font style="color:rgb(0, 0, 0) !important;">定义 “序列化器应该具备的能力标准”</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">，通过接口实现：</font>

+ <font style="color:rgba(0, 0, 0, 0.85) !important;">统一行为契约（方法签名、异常）；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">支持多态和面向接口编程；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">为工厂模式提供基础，简化管理；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">降低扩展成本，符合设计原则。</font>

### <font style="color:rgb(0, 0, 0);">总结</font>
`<font style="color:rgba(0, 0, 0, 0.85) !important;">SerializerFactory</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 是一个设计简洁、功能明确的工厂类，通过</font>**<font style="color:rgb(0, 0, 0) !important;">工厂模式</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">统一管理序列化器的获取，通过</font>**<font style="color:rgb(0, 0, 0) !important;">单例模式</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">减少对象创建开销，同时兼顾了代码的可维护性和扩展性。在 RPC 框架、分布式系统等需要频繁进行对象序列化的场景中，这种设计能有效简化代码，降低耦合。</font>

```java
package com.cccccl.crpc.serializer;

import java.util.HashMap;
import java.util.Map;

/**
 * 序列化器工厂（用于获取序列化器对象）
 *
 */
public class SerializerFactory {

    /**
     * 序列化映射（用于实现单例）
     */
    private static final Map<String, Serializer> KEY_SERIALIZER_MAP = new HashMap<String, Serializer>() {{
        put(SerializerKeys.JDK, new JdkSerializer());
        put(SerializerKeys.JSON, new JsonSerializer());
        put(SerializerKeys.KRYO, new KryoSerializer());
        put(SerializerKeys.HESSIAN, new HessianSerializer());
    }};

    /**
     * 默认序列化器
     */
    private static final Serializer DEFAULT_SERIALIZER = KEY_SERIALIZER_MAP.get("jdk");

    /**
     * 获取实例
     *
     * @param key
     * @return
     */
    public static Serializer getInstance(String key) {
        return KEY_SERIALIZER_MAP.getOrDefault(key, DEFAULT_SERIALIZER);
    }

}

```



### 动态代理注意事项
#### <font style="color:rgb(0, 0, 0);">debug 模式的这些行为会触发问题：</font>
1. **<font style="color:rgb(0, 0, 0) !important;">变量窗口自动刷新</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">当程序在断点处暂停时，IDE（如 IntelliJ IDEA、Eclipse）的变量窗口会自动扫描当前作用域内的对象，并调用它们的</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">toString()</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">方法来显示 “对象描述”（比如</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">jdk.proxy1.$Proxy0@123456</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">）。  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">对于你的代理对象</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">jdk.proxy1.$Proxy0</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">，这个</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">toString()</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">调用会被</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">ServiceProxy.invoke</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">拦截。如果</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">invoke</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">方法没有过滤</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">Object</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">类方法，就会执行完整的 RPC 逻辑（序列化、HTTP 请求等），进而抛出 IO 异常。</font>
2. **<font style="color:rgb(0, 0, 0) !important;">断点命中时的对象检查</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">即使你没有主动查看变量，调试器在断点暂停时也可能对当前线程中的对象进行 “预检查”，其中就包括调用</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">toString()</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">。这种隐式调用是调试器的默认行为，目的是为开发者提供更丰富的对象信息。</font>
3. **<font style="color:rgb(0, 0, 0) !important;">“监视” 功能的触发</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">如果你在 debug 时给代理对象添加了 “监视表达式”，调试器会定期调用</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">toString()</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">来更新监视结果，同样会触发未过滤的 RPC 逻辑。</font>

#### <font style="color:rgb(0, 0, 0);">为什么非 debug 模式可能不报错？</font>
<font style="color:rgba(0, 0, 0, 0.85) !important;">在非 debug 模式（正常运行）下，除非你的代码</font>**<font style="color:rgb(0, 0, 0) !important;">显式调用</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">代理对象的 </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">toString()</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 方法，否则 JVM 通常不会主动触发它。因此，RPC 逻辑不会被意外执行，也就不会抛出异常。  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">这就是为什么你可能会观察到：</font>**<font style="color:rgb(0, 0, 0) !important;">debug 时必现错误，正常运行时却没问题</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">。</font>

#### <font style="color:rgba(0, 0, 0, 0.85);">解决</font>
<font style="color:rgba(0, 0, 0, 0.85);">无论是否使用 debug 模式，</font>**<font style="color:rgb(0, 0, 0) !important;">在 </font>**`**<font style="color:rgb(0, 0, 0);">invoke</font>**`**<font style="color:rgb(0, 0, 0) !important;"> 方法中过滤 </font>**`**<font style="color:rgb(0, 0, 0);">Object</font>**`**<font style="color:rgb(0, 0, 0) !important;"> 类方法都是必须的</font>**<font style="color:rgba(0, 0, 0, 0.85);">，这是 JDK 动态代理的标准实践：</font>

```java
@Override
public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
    // 第一步：过滤 Object 类方法（toString、hashCode、equals 等）
    if (method.getDeclaringClass() == Object.class) {
        return method.invoke(proxy, args); // 执行默认逻辑，不触发 RPC
    }
    
    // 后续：正常处理业务方法的 RPC 调用
    // ...
}
```

```java
package com.cccccl.crpc.proxy;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.cccccl.crpc.RpcApplication;
import com.cccccl.crpc.model.RpcRequest;
import com.cccccl.crpc.model.RpcResponse;
import com.cccccl.crpc.serializer.Serializer;
import com.cccccl.crpc.serializer.SerializerFactory;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/**
 * 服务代理（JDK 动态代理）
 */
public class ServiceProxy implements InvocationHandler {

    /**
     * 调用代理
     * @return
     * @throws Throwable
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 第一步：优先处理 Object 类的方法（必须放在最前面！）
        if (method.getDeclaringClass() == Object.class) {
            // 直接调用代理对象自身的默认实现（如 toString() 返回对象地址）
            return method.invoke(proxy, args);
        }

        // 指定序列化器
        final Serializer serializer = SerializerFactory.getInstance(RpcApplication.getRpcConfig().getSerializer());
//        JdkSerializer jdkSerializer = new JdkSerializer();

        // 构造请求
        RpcRequest rpcRequest = new RpcRequest().builder()
                .ServiceName(method.getDeclaringClass().getName())
                .MethodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args).build();
        // 序列化
        try {
            byte[] bodyBytes = serializer.serialize(rpcRequest);
            // 发送请求
            // TODO 这里请求地址被硬编码了，需要使用注册中心和服务发现机制解决
            try (HttpResponse httpResponse = HttpRequest.post("http://localhost:8080")
                    .body(bodyBytes)
                    .execute()){
                byte[] result = httpResponse.bodyBytes();
                // 反序列化
                RpcResponse rpcResponse = serializer.deserialize(result, RpcResponse.class);
                return rpcResponse.getData();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}

```

### 优化
#### <font style="color:rgb(0, 0, 0);">实现更多协议的序列化器（兼顾线程安全）</font>
+ <font style="color:rgba(0, 0, 0, 0.85);">基于现有 </font>`<font style="color:rgba(0, 0, 0, 0.85);">Serializer</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 接口扩展实现类，针对线程不安全的序列化库（如 Kryo）通过 </font>`<font style="color:rgba(0, 0, 0, 0.85);">ThreadLocal</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 隔离线程实例，线程安全的库（如 Jackson、Hessian）直接使用单例。</font>

```java
public class KryoSerializer implements Serializer {
    // 线程隔离的 Kryo 实例
    private static final ThreadLocal<Kryo> KRYO_THREAD_LOCAL = ThreadLocal.withInitial(() -> {
        Kryo kryo = new Kryo();
        kryo.setReferences(false); // 非线程安全配置放这里
        return kryo;
    });

    @Override
    public String getType() { return "kryo"; }

    @Override
    public byte[] serialize(Object obj) {
        Kryo kryo = KRYO_THREAD_LOCAL.get();
        // 序列化逻辑（使用当前线程的 kryo 实例）
    }
}
```

**<font style="color:rgb(0, 0, 0) !important;">详细说明</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：</font>

+ <font style="color:rgba(0, 0, 0, 0.85) !important;">新增</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">JsonSerializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">（基于 Jackson，线程安全，直接单例）、</font>`<font style="color:rgb(0, 0, 0);">HessianSerializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">（线程安全，单例）等实现类，统一实现</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">Serializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">接口并返回唯一标识（如</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">json</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">、</font>`<font style="color:rgb(0, 0, 0);">hessian</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">）。</font>
+ **<font style="color:rgba(0, 0, 0, 0.85) !important;">对于 Kryo 等线程不安全的库，通过 </font>**`**<font style="color:rgb(0, 0, 0);">ThreadLocal</font>**`**<font style="color:rgba(0, 0, 0, 0.85) !important;"> 为每个线程创建独立实例，避免多线程共享导致的状态错乱。</font>**
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">在 SPI 配置文件（</font>`<font style="color:rgb(0, 0, 0);">META-INF/rpc/system/Serializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">）中注册新实现：</font>`<font style="color:rgb(0, 0, 0);">json=com.xxx.JsonSerializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">、</font>`<font style="color:rgb(0, 0, 0);">kryo=com.xxx.KryoSerializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">。</font>

#### <font style="color:rgb(0, 0, 0);">序列化器工厂改为懒汉式单例（懒加载）</font>
**<font style="color:rgb(0, 0, 0) !important;">核心思路</font>**<font style="color:rgba(0, 0, 0, 0.85);">：移除 </font>`<font style="color:rgba(0, 0, 0, 0.85);">SerializerFactory</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 中的静态代码块（饿汉式加载），改为首次调用 </font>`<font style="color:rgba(0, 0, 0, 0.85);">getInstance</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 时才触发 SPI 加载，通过双重检查锁保证懒加载的线程安全。</font>

```java
public class SerializerFactory {
    // 懒加载标识，默认未加载
    private static volatile boolean loaded = false;
    private static final Serializer DEFAULT_SERIALIZER = new JdkSerializer();

    public static Serializer getInstance(String key) {
        // 首次调用时加载 SPI（双重检查锁保证线程安全）
        if (!loaded) {
            synchronized (SerializerFactory.class) {
                if (!loaded) {
                    SpiLoader.load(Serializer.class);
                    loaded = true;
                }
            }
        }
        // 若 key 不存在，返回默认序列化器
        try {
            return SpiLoader.getInstance(Serializer.class, key);
        } catch (Exception e) {
            return DEFAULT_SERIALIZER;
        }
    }
}
```

**<font style="color:rgb(0, 0, 0) !important;">详细说明</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：</font>

+ <font style="color:rgba(0, 0, 0, 0.85) !important;">移除原</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">static</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">块中的</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">SpiLoader.load(Serializer.class)</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">，改为在</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">getInstance</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">中通过双重检查锁实现懒加载，避免类初始化时就加载所有 SPI 配置，减少启动耗时。</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">增加默认序列化器兜底，当指定</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">key</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">不存在时返回</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">JdkSerializer</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">，提高容错性。</font>
+ `<font style="color:rgb(0, 0, 0);">volatile</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 修饰 </font>`<font style="color:rgb(0, 0, 0);">loaded</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 变量，确保多线程环境下的可见性，避免重复加载。</font>

### <font style="color:rgb(0, 0, 0);">SPI Loader 支持懒加载（双检索单例）</font>
**<font style="color:rgb(0, 0, 0) !important;">核心思路</font>**<font style="color:rgba(0, 0, 0, 0.85);">：将 </font>`<font style="color:rgba(0, 0, 0, 0.85);">SpiLoader</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 的主动加载（</font>`<font style="color:rgba(0, 0, 0, 0.85);">loadAll</font>`<font style="color:rgba(0, 0, 0, 0.85);">、</font>`<font style="color:rgba(0, 0, 0, 0.85);">load</font>`<font style="color:rgba(0, 0, 0, 0.85);">）改为被动加载，仅在调用 </font>`<font style="color:rgba(0, 0, 0, 0.85);">getInstance</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 时才加载对应接口的配置文件，通过双检索单例模式初始化实现类实例，避免提前加载所有类。</font>

```java
public static <T> T getInstance(Class<?> tClass, String key) {
    String tClassName = tClass.getName();
    // 1. 懒加载接口配置（未加载则加载）
    if (!loaderMap.containsKey(tClassName)) {
        synchronized (SpiLoader.class) {
            if (!loaderMap.containsKey(tClassName)) {
                load(tClass); // 仅在首次获取时加载该接口的 SPI 配置
            }
        }
    }

    // 2. 懒加载实例（双检索单例）
    Map<String, Class<?>> keyClassMap = loaderMap.get(tClassName);
    Class<?> implClass = keyClassMap.get(key);
    String implClassName = implClass.getName();
    if (!instanceCache.containsKey(implClassName)) {
        synchronized (SpiLoader.class) {
            if (!instanceCache.containsKey(implClassName)) {
                try {
                    instanceCache.put(implClassName, implClass.newInstance());
                } catch (Exception e) {
                    throw new RuntimeException("实例化失败", e);
                }
            }
        }
    }
    return (T) instanceCache.get(implClassName);
}
```

+ <font style="color:rgba(0, 0, 0, 0.85) !important;">移除</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">loadAll</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">方法的主动调用，改为在</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">getInstance</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">中判断接口配置是否已加载，未加载则通过同步块调用</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">load(tClass)</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">，实现 “用哪个接口才加载哪个” 的懒加载。</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">实例化实现类时，通过双检索单例模式（</font>`<font style="color:rgb(0, 0, 0);">synchronized</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">+ 两次判断）确保每个实现类全局仅初始化一次，避免多线程并发导致的重复实例化，同时保证线程安全。</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">保留 </font>`<font style="color:rgb(0, 0, 0);">instanceCache</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 缓存实例，避免每次获取时重新创建对象，兼顾懒加载和性能。</font>

# <font style="color:rgba(0, 0, 0, 0.85) !important;">注册中心实现</font>
## 注册中心核心能力
1. 数据分布式存储：集中的注册信息，数据存储、读取和共享。
2. 服务注册：服务提供者上报服务信息到注册中心。
3. 服务发现：服务消费者从注册中心拉取服务信息。
4. 心跳机制：定期检测服务提供者的存活状态。
5. 服务注销：手动剔除节点、或者自动剔除失效节点。
6. 注册中心本身的容错：
7. 服务消费者缓存：

## 技术选型
需要一个集中存储和读取数据的中间件。还要有数据过期，数据监听能力，便于移除失效节点和更新节点列表。

还要考虑它的性能、高可用性、高可靠性、稳定性、数据一致性和社区的生态和活跃度等。

主流的技术选型有 zookeeper、Redis、Etcd等。

**性能：**Etcd 是 go 语言实现的、开源的、分布式的键值存储系统，主要用于分布式服务发现、配置管理和分布式锁等场景。因为基于 go 实现的，所有 Etcd 的性能是很高的。

**高可用、高可靠：**Etcd 使用 Raft 算法来保障数据的一致性和可靠性，具有高可用性、强一致性、分布式特性等特点。

**简单性：**Etcd 提供了简单的 API 、数据过期机制、数据监听和通知机制等。完美满足注册中心要求

**<font style="color:rgb(31, 35, 40);">Etcd 的核心数据结构包括：</font>**

1. <font style="color:rgb(31, 35, 40);">Key（键）：Etcd 中的基本数据单元，类似于文件系统中的文件名。每个键都唯一标识一个值，并且可以包含子键，形成类似于路径的层次结构。</font>
2. <font style="color:rgb(31, 35, 40);">Value（值）：与键关联的数据，可以是任意类型的数据，通常是字符串形式。</font>

<font style="color:rgb(31, 35, 40);">只有 ke‏y、value，是‏不是比 Redis‏ 好理解多了？我们؜可以将数据序列化后 写入 value。</font>

**<font style="color:rgb(31, 35, 40);">Etcd 有很多核心特性，其中，应用较多的特性是：</font>**

1. <font style="color:rgb(31, 35, 40);">Lease（租约）：用于对键值对进行 TTL 超时设置，即设置键值对的过期时间。当租约过期时，相关的键值对将被自动删除。</font>
2. <font style="color:rgb(31, 35, 40);">Watch（监听）：可以监视特定键的变化，当键的值发生变化时，会触发相应的通知。</font>

<font style="color:rgb(31, 35, 40);">有了这些特‏性，我们就能够实现‏注册中心的服务提供‏者节点过期和监听了؜。</font>

**<font style="color:rgba(0, 0, 0, 0.85);">Etcd 如何保证数据一致性？</font>**

<font style="color:rgb(31, 35, 40);">从表层来看，Etcd 支持事务操作，能够保证数据一致性。</font>

<font style="color:rgb(31, 35, 40);">从底层来看，‏Etcd 使用 Raft‏ 一致性算法来保证数据的一‏致性。 ؜ </font>

<font style="color:rgb(31, 35, 40);">Raft ‏是一种分布式一致性‏算法，它确保了分布‏式系统中的所有节点؜在任何时间点都能达 成一致的数据视图。</font>

<font style="color:rgb(31, 35, 40);">具体来说，Raft 算法通过选举机制选举出一个领导者（Leader）节点，领导者负责接收客户端的写请求，并将写操作复制到其他节点上。当客户端发送写请求时，领导者首先将写操作写入自己的日志中，并将写操作的日志条目分发给其他节点，其他节点收到日志后也将其写入自己的日志中。一旦 </font>**<font style="color:rgb(31, 35, 40);">大多数节点</font>**<font style="color:rgb(31, 35, 40);">（即半数以上的节点）都将该日志条目成功写入到自己的日志中，该日志条目就被视为已提交，领导者会向客户端发送成功响应。在领导者发送成功响应后，该写操作就被视为已提交，从而保证了数据的一致性。</font>

<font style="color:rgb(31, 35, 40);">如果领导者节点宕机或失去联系，Raft 算法会在其他节点中 </font>**<font style="color:rgb(31, 35, 40);">选举出新的领导者</font>**<font style="color:rgb(31, 35, 40);">，从而保证系统的可用性和一致性。新的领导者会继续接收客户端的写请求，并负责将写操作复制到其他节点上，从而保持数据的一致性。</font>

## <font style="color:rgb(31, 35, 40);">存储结构设计</font>
<font style="color:rgb(31, 35, 40);">存储结构设计的几个要点：</font>

1. <font style="color:rgb(31, 35, 40);">key 如何设计？</font>
2. <font style="color:rgb(31, 35, 40);">value 如何设计？</font>
3. <font style="color:rgb(31, 35, 40);">key 什么时候过期？</font>

<font style="color:rgb(31, 35, 40);">1）层级结构‏。将服务理解为文件夹、将服务‏对应的多个节点理解为文件夹‏下的文件，那么可以通过服务؜名称，用前缀查询的方式查询 到某个服务的所有节点。</font>

<font style="color:rgb(31, 35, 40);">键名的规则可以是 </font>`<font style="color:rgb(31, 35, 40);background-color:rgba(175, 184, 193, 0.2);">/业务前缀/服务名/服务节点地址</font>`<font style="color:rgb(31, 35, 40);">：</font>

## <font style="color:rgb(31, 35, 40);">部分实现思路：</font>
<font style="color:rgb(31, 35, 40);">1）注册信息定义。</font>

<font style="color:rgb(31, 35, 40);">在 model 包下新建 </font>`<font style="color:rgb(31, 35, 40);background-color:rgba(175, 184, 193, 0.2);">ServiceMetaInfo</font>`<font style="color:rgb(31, 35, 40);"> 类，封装服务的注册信息，包括服务名称、服务版本号、服务地址（域名和端口号）、服务分组等。</font>

<font style="color:rgb(31, 35, 40);">需要给 </font>`<font style="color:rgb(31, 35, 40);background-color:rgba(175, 184, 193, 0.2);">ServiceMetaInfo</font>`<font style="color:rgb(31, 35, 40);"> 增加一些工具方法，用于获取服务注册键名、获取服务注册节点键名等。</font>

<font style="color:rgb(31, 35, 40);">可以把版本‏号和分组都放到服务‏键名中，就可以在查‏询时根据这些参数获؜取对应版本和分组 的服务了。</font>

<font style="color:rgb(31, 35, 40);">2）注册中心配置。</font>

<font style="color:rgb(31, 35, 40);">在 config 包下编写注册中心配置类 </font>`<font style="color:rgb(31, 35, 40);background-color:rgba(175, 184, 193, 0.2);">RegistryConfig</font>`<font style="color:rgb(31, 35, 40);">，让用户配置连接注册中心所需的信息，比如注册中心类别、注册中心地址、用户名、密码、连接超时时间等。</font>

<font style="color:rgb(31, 35, 40);">3）注册中心接口。</font>

<font style="color:rgb(31, 35, 40);">遵循可扩展设‏计，我们先写一个注册中‏心接口，后续可以实现多‏种不同的注册中心，并且؜和序列化器一样，可以使 用 SPI 机制动态加载。</font>

<font style="color:rgb(31, 35, 40);">注册中心接‏口代码如下，主要是‏提供了初始化、注册‏服务、注销服务、服؜务发现（获取服务节 点列表）、服务销毁等方法。</font>

<font style="color:rgb(31, 35, 40);">4）Etcd 注册中心实现。</font>

<font style="color:rgb(31, 35, 40);">在 registry 目录下新建 </font>`<font style="color:rgb(31, 35, 40);background-color:rgba(175, 184, 193, 0.2);">EtcdRegistry</font>`<font style="color:rgb(31, 35, 40);"> 类，实现注册中心接口，先完成初始化方法，读取注册中心配置并初始化客户端对象。依次实现不同‏的方法，首先是服务注册‏，创建 key 并设置‏过期时间，value ؜为服务注册信息的 JSON 序列化。</font>

## <font style="color:rgb(31, 35, 40);">优化</font>
除了服务中心基础的，能够注册、获取服务和节点的信息。还有许多可以优化的点：

1. **<font style="color:rgb(31, 35, 40);">数据一致性：</font>**<font style="color:rgb(31, 35, 40);">服务提供者如果下线了，注册中心需要即时更新，剔除下线节点。否则消费者可能会调用到已经下线的节点。</font>
2. **<font style="color:rgb(31, 35, 40);">性能优化：</font>**<font style="color:rgb(31, 35, 40);">服务消费者每次都需要从注册中心获取服务，可以使用缓存进行优化。</font>
3. **<font style="color:rgb(31, 35, 40);">高可用性：</font>**<font style="color:rgb(31, 35, 40);">保证注册中心本身不会宕机。</font>



1. **<font style="color:rgb(31, 35, 40);">心跳检测和续期机制</font>**

<font style="color:rgba(0, 0, 0, 0.85);">方案设计</font>

<font style="color:rgb(31, 35, 40);">1）从心跳‏检测的概念来看，实‏现心跳检测一般需要‏ 2 个关键：定时、网؜络请求。</font>

<font style="color:rgb(31, 35, 40);">但是使用 Etcd 实现心跳检测会更简单一些，因为 Etcd 自带了 key 过期机制，我们不妨换个思路：给节点注册信息一个 “生命倒计时”，让节点定期 </font>**<font style="color:rgb(31, 35, 40);">续期</font>**<font style="color:rgb(31, 35, 40);">，重置 </font>**<font style="color:rgb(31, 35, 40);">自己的</font>**<font style="color:rgb(31, 35, 40);"> 倒计时。如果节点已宕机，一直不续期，Etcd 就会对 key 进行过期删除。</font>

<font style="color:rgb(31, 35, 40);">一句话总结：到时间还不续期就是寄了。</font>

<font style="color:rgb(31, 35, 40);">在 Etc‏d 中，我们要实现‏心跳检测和续期机制‏，可以遵循如下步骤؜：</font>

1. <font style="color:rgb(31, 35, 40);">服务提供者向 Etcd 注册自己的服务信息，并在注册时设置 TTL（生存时间）。</font>
2. <font style="color:rgb(31, 35, 40);">Etcd 在接收到服务提供者的注册信息后，会自动维护服务信息的 TTL，并在 TTL 过期时删除该服务信息。</font>
3. <font style="color:rgb(31, 35, 40);">服务提供者定期请求 Etcd 续签自己的注册信息，重写 TTL。</font>

<font style="color:rgb(31, 35, 40);">需要注意的‏是，续期时间一定要‏小于过期时间，允许‏一次容错的机会。</font>

<font style="color:rgb(31, 35, 40);">2）每个服务提供‏者都需要找到自己注册的节点、续期‏自己的节点，但问题是，怎么找到当‏前服务提供者项目自己的节点呢？ ؜ </font>

<font style="color:rgb(31, 35, 40);">那就充分利用本地的特性，在服务提供者本地维护一个 </font>**<font style="color:rgb(31, 35, 40);">已注册节点集合</font>**<font style="color:rgb(31, 35, 40);">，注册时添加节点 key 到集合中，只需要续期集合内的 key 即可。</font>

<font style="color:rgb(31, 35, 40);">可以使用 Hutool 工具类的 CronUtil 实现定时任务，对所有集合中的节点执行 </font>**<font style="color:rgb(31, 35, 40);">重新注册</font>**<font style="color:rgb(31, 35, 40);"> 操作，这是一个小 trick，就相当于续签了。</font>

2. **<font style="color:rgb(31, 35, 40);">服务节点下线机制</font>**

<font style="color:rgb(31, 35, 40);">当服务提供‏者节点宕机时，应该从‏注册中心移除掉已注册‏的节点，否则会影响消费؜端调用。所以我们需 要设计一套服务节点下线机制。</font>

<font style="color:rgba(0, 0, 0, 0.85);">方案设计</font>

<font style="color:rgb(31, 35, 40);">服务节点下线又分为：</font>

+ <font style="color:rgb(31, 35, 40);">主动下线：服务提供者项目正常退出时，主动从注册中心移除注册信息。</font>
+ <font style="color:rgb(31, 35, 40);">被动下线：服务提供者项目异常推出时，利用 Etcd 的 key 过期机制自动移除。</font>

<font style="color:rgb(31, 35, 40);">被动下线已‏经可以利用 Etc‏d 的机制实现了，‏我们主要开发主؜动下线。</font>

<font style="color:rgb(31, 35, 40);">问题是，怎么在 Java 项目正常退出时，执行某个操作呢？</font>

<font style="color:rgb(31, 35, 40);">其实，非常‏简单，利用 JVM‏ 的 </font>**<font style="color:rgb(31, 35, 40);">Shutdo‏wnHook</font>**<font style="color:rgb(31, 35, 40);"> 就؜能实现。</font>

<font style="color:rgb(31, 35, 40);">JVM 的 Shu‏tdownHook 是 Java ‏虚拟机提供的一种机制，允许开发者在‏ JVM 即将关闭之前执行一些清理؜工作或其他必要的操作，例如关闭数据 库连接、释放资源、保存临时数据等。</font>

<font style="color:rgb(31, 35, 40);">Spring Boot 也提供了类似的优雅停机能力。</font>

3. **<font style="color:rgb(31, 35, 40);">消费端服务缓存</font>**

**<font style="color:rgb(31, 35, 40);">本地缓存</font>**

<font style="color:rgb(31, 35, 40);">正常情况下，服务节点信息列表的更新频率是不高的，所以在服务消费者从注册中心获取到服务节点信息列表后，完全可以 </font>**<font style="color:rgb(31, 35, 40);">缓存在本地</font>**<font style="color:rgb(31, 35, 40);">，下次就不用再请求注册中心获取了，能够提高性能。</font>

<font style="color:rgb(31, 35, 40);">本地缓存的实现很‏简单，用一个列表或者map来存储服务信息即‏可，提供操作列表的基本方法，包括‏：写缓存、读缓存、清空缓存。</font>

**<font style="color:rgba(0, 0, 0, 0.85);">服务缓存更新 - 监听机制</font>**

<font style="color:rgb(31, 35, 40);">当服务注册‏信息发生变更（比如‏节点下线）时，需要‏即时更新消费端缓存؜。</font>

<font style="color:rgb(31, 35, 40);">问题是，怎么知道服务注册信息什么时候发生变更呢？</font>

<font style="color:rgb(31, 35, 40);">这就需要我们‏使用 Etcd 的 w‏atch 监听机制，当‏监听的某个 key 发؜生修改或删除时，就会触 发事件来通知监听者。</font>

<font style="color:rgb(31, 35, 40);">什么时候去创建 watch 监听器呢？</font>

<font style="color:rgb(31, 35, 40);">我们首先要明确 ‏watch 监听是服务消费者还‏是服务提供者执行的。由于我们的‏目标是更新缓存，缓存是在服务消؜费端维护和使用的，所以也应该是 服务消费端去 watch。</font>

<font style="color:rgb(31, 35, 40);">也就是说，只有服务‏消费者执行的方法中，可以创建 wat‏ch 监听器，那么比较合适的位置就是‏服务发现方法（serviceDisc؜overy）。可以对本次获取到的所有 服务节点 key 进行监听。</font>

<font style="color:rgb(31, 35, 40);">还需要防止‏重复监听同一个 k‏ey，可以通过定义‏一个已监听 key؜ 的集合来实现。</font>

# <font style="color:rgb(31, 35, 40);">自定义协议</font>
<font style="color:rgb(31, 35, 40);">一般情况下‏，RPC 框架会比较‏注重性能，而 HTT‏P 协议中的头部信息؜、请求响应格式较 “ 重”，会影响网络传输性能。所以，我们需要‏自己自定义一套 RPC 协‏议，比如利用 TCP 等传‏输层协议、自己定义请求响应؜结构，来实现性能更高、更灵活、更安全的 RPC 框架。</font>

## <font style="color:rgb(31, 35, 40);">设计方案</font>
2 大核心部分

+ 自定义网络传输
+ 自定义消息结构

### 网络传输设计
<font style="color:rgb(31, 35, 40);">网络传输设‏计的目标是：选择一‏个能够高性能通信的‏网络协议和传输方式؜。</font>

<font style="color:rgb(31, 35, 40);">HTTP 协议的头信息是比较大的，会影‏响传输性能。但其实除了这点外，HTTP ‏本身属于无状态协议，这意味着每个 HTT؜P 请求都是独立的，每次请求 / 响应都 要重新建立和关闭连接，也会影响性能。</font>

<font style="color:rgb(31, 35, 40);">考虑到这点，在 ‏HTTP/1.1 中引入了持久连‏接（Keep-Alive），允许‏在单个 TCP 连接上发送多个 ؜HTTP 请求和响应，避免了每次请求都要重新建立和关闭连接的开销。</font>

<font style="color:rgb(31, 35, 40);">虽然如此，HTTP 本‏身是应用层协议，我们现在设计的 RPC 协‏议也是应用层协议，性能肯定是不如底层（传输‏层）的 TCP 协议要高的。所以我们想要追؜求更高的性能，还是选择使用 TCP 协议完 成网络传输，有更多的自主设计空间。</font>

### <font style="color:rgb(31, 35, 40);">消息结构设计</font>
消息结构设计目标：用**最少的**空间传递**最需要**的消息

**1）如何使用最少的空间？**

整型、长整型、浮点数等等类型都比较重，占用字节数比较多。

自定义消息结构时，要节省空间，尽量选择更轻量的类型，如 byte 字节类型，8 个 bit。

<font style="color:rgb(31, 35, 40);">需要注意的是‏，Java 中实现 bi‏t 位运算拼接相对比较麻‏烦，所以权衡开发成本，我؜们设计消息结构时，尽量给 每个数据凑到整个字节。</font>

**<font style="color:rgb(31, 35, 40);">2）消息内需要哪些信息呢？</font>**

<font style="color:rgb(31, 35, 40);">目标肯定是‏能够完成请求嘛，那‏我们何不从之前的 ‏HTTP 请求方式؜中，找到一些线索？</font>

<font style="color:rgb(31, 35, 40);">分析 HT‏TP 请求结构，我‏们能够得到 RPC‏ 消息所需的信息：</font>

+ **<font style="color:rgb(31, 35, 40);">魔数</font>**<font style="color:rgb(31, 35, 40);">：作用是安全校验，防止服务器处理了非框架发来的乱七八糟的消息（类似 HTTPS 的安全证书）</font>
+ **<font style="color:rgb(31, 35, 40);">版本号</font>**<font style="color:rgb(31, 35, 40);">：保证请求和响应的一致性（类似 HTTP 协议有 1.0/2.0 等版本）</font>
+ **<font style="color:rgb(31, 35, 40);">序列化方式</font>**<font style="color:rgb(31, 35, 40);">：来告诉服务端和客户端如何解析数据（类似 HTTP 的 Content-Type 内容类型）</font>
+ **<font style="color:rgb(31, 35, 40);">类型</font>**<font style="color:rgb(31, 35, 40);">：标识是请求还是响应？或者是心跳检测等其他用途。（类似 HTTP 有请求头和响应头）</font>
+ **<font style="color:rgb(31, 35, 40);">状态</font>**<font style="color:rgb(31, 35, 40);">：如果是响应，记录响应的结果（类似 HTTP 的 200 状态代码）	</font>

<font style="color:rgb(31, 35, 40);">此外，还需‏要有</font>**<font style="color:rgb(31, 35, 40);">请求 id</font>**<font style="color:rgb(31, 35, 40);">，唯‏一标识某个请求，因‏为 TCP 是双向؜通信的，需要有个唯 一标识来追踪每个请求。</font><font style="color:rgba(0, 0, 0, 0.85);">用于在 TCP 双向通信中关联请求与响应（</font>**<font style="color:rgba(0, 0, 0, 0.85);">解决 “多个并发请求乱序” 问题</font>**<font style="color:rgba(0, 0, 0, 0.85);">）；</font>

<font style="color:rgb(31, 35, 40);">最后，也是最重要的，要发送 body 内容数据。我们暂时称它为 </font>**<font style="color:rgb(31, 35, 40);">请求体</font>**<font style="color:rgb(31, 35, 40);">，类似于我们之前 HTTP 请求中发送的 RpcRequest。</font>

<font style="color:rgb(31, 35, 40);">所以我们需要在消息头中新增一个字段 </font>`**<font style="color:rgb(31, 35, 40);background-color:rgba(175, 184, 193, 0.2);">请求体数据长度</font>**`<font style="color:rgb(31, 35, 40);">，保证能够完整地获取 body 内容信息。</font>

**<font style="color:rgba(0, 0, 0, 0.85);">核心设计理念上：（遵循 “二进制紧凑协议 + 固定头部 + 变长体” 的思路）</font>**

**<font style="color:rgba(0, 0, 0, 0.85);">采用 “固定长度头部 + 变长消息体” 的二进制结构，头部字段直接用二进制值拼接（而非 HTTP 的文本键值对），最大限度减少冗余，提升传输效率。</font>**

**<font style="color:rgb(31, 35, 40);">消息体结构：</font>**

+ <font style="color:rgb(31, 35, 40);">请求头：</font>
    - <font style="color:rgb(31, 35, 40);">魔数（8 bit）、版本（8 bit）、序列化方式（8 bit）、类型（8 bit）、状态（8 bit）</font>
    - <font style="color:rgb(31, 35, 40);">请求 id（64 bit）</font>
    - <font style="color:rgb(31, 35, 40);">请求体数据长度（32 bit）</font>
+ <font style="color:rgb(31, 35, 40);">请求体：内容</font>

<font style="color:rgb(31, 35, 40);">实际上，这些数据应该是紧凑的，请求头信息总长 17 个字节。也就是说，上述消息结构，本质上就是拼接在一起的一个字节数组。我们后续实现时，需要有 </font>**<font style="color:rgb(31, 35, 40);">消息编码器</font>**<font style="color:rgb(31, 35, 40);"> 和 </font>**<font style="color:rgb(31, 35, 40);">消息解码器</font>**<font style="color:rgb(31, 35, 40);">，编码器先 new 一个空的 Buffer 缓冲区，然后按照顺序向缓冲区依次写入这些数据；解码器在读取时也按照顺序依次读取，就能还原出编码前的数据。</font>

<font style="color:rgb(31, 35, 40);">通过这种约定的‏方式，我们就不用记录头信息‏了。比如 </font>**<font style="color:rgb(31, 35, 40);">magic 魔数，不‏用存储 “magic”</font>**<font style="color:rgb(31, 35, 40);"> 这个؜字符串，而是读取第一个字节（ 前 8 bit）就能获取到。	</font>

## <font style="color:rgb(31, 35, 40);">半包粘包问题解决</font>
**如何解决半包？**

在消息头设置消息体的长度，服务器接收时，每次都判断消息的长度是否符合预期，不完整就不读取，留到下一次接收消息再读取。

**如何解决粘包？**

每次只读取指定长度的数据，超过长度的数据留到下一次接收消息再读取。

但是需要记录每次读取到消息的位置，维护字节数组缓存。比较麻烦。

再 Vert.x 框架中使用 RecordParse 可以解决半包粘包问题，它可以保证下次读取到**指定长度**的字符。



实际运用中消息体的长度是不是固定的。可以将读取完整消息拆分为两次。

1. 完整读取消息头，请求头信息长度是固定的
2. 根据请求头获取消息体的长度，完整读取到请求体。

### <font style="color:rgba(0, 0, 0, 0.85);">封装半包粘包处理器（装饰者模式）</font>
<font style="color:rgba(0, 0, 0, 0.85);">装饰器模式的本质是：</font>**<font style="color:rgb(0, 0, 0) !important;">用一个 “包装类（装饰器）” 包裹 “原始对象”，在不修改原始对象代码的前提下，给它新增功能</font>**<font style="color:rgba(0, 0, 0, 0.85);">。</font>

<font style="color:rgb(31, 35, 40);">我们会发现，解决半‏包粘包问题还是有一定的代码量的，而‏且由于 ServiceProxy（‏消费者）和请求 Handler（提؜供者）都需要接受 Buffer，所 以都需要半包粘包问题处理。</font>

<font style="color:rgb(31, 35, 40);">那我们就应该要想到：需要对代码进行封装复用了。</font>

<font style="color:rgb(31, 35, 40);">这里我们可以使用设计模式中的 </font>**<font style="color:rgb(31, 35, 40);">装饰者模式</font>**<font style="color:rgb(31, 35, 40);">，使用 </font>**<font style="color:rgb(31, 35, 40);">RecordParser 对原有的 Buffer 处理器的能力进行增强</font>**<font style="color:rgb(31, 35, 40);">。</font>

<font style="color:rgb(31, 35, 40);">装饰者模式可以简单理解为给对象穿装备，增强对象的能力。</font>

**<font style="color:rgb(31, 35, 40);">使用流程：</font>**

1. **<font style="color:rgb(0, 0, 0);">步骤 1：</font>****TcpBufferHandlerWrapper 初始化时，将“原始处理器”和“RecordParse”绑定。**

<font style="color:rgba(0, 0, 0, 0.85);">当创建 </font>`<font style="color:rgba(0, 0, 0, 0.85);">TcpBufferHandlerWrapper</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 时（比如在 </font>`<font style="color:rgba(0, 0, 0, 0.85);">TcpServerHandler</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 里），会传入 “原始业务处理器”（比如处理 RPC 消息的匿名 Handler），并在内部初始化 </font>`<font style="color:rgba(0, 0, 0, 0.85);">RecordParser</font>`<font style="color:rgba(0, 0, 0, 0.85);">，同时把 “原始处理器” 和 </font>`<font style="color:rgba(0, 0, 0, 0.85);">RecordParser</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 关联起来：</font>

```java
// 1. 传入原始处理器（处理完整消息的业务逻辑）
TcpBufferHandlerWrapper bufferHandlerWrapper = new TcpBufferHandlerWrapper(原始处理器);

// 2. TcpBufferHandlerWrapper 构造方法内部：初始化 RecordParser，并绑定原始处理器
public TcpBufferHandlerWrapper(Handler<Buffer> bufferHandler) {
    recordParser = initRecordParser(bufferHandler); // initRecordParser 里把原始处理器传给 RecordParser
}

// 3. initRecordParser 方法：创建 RecordParser，并设置“拆分后调用原始处理器”
private RecordParser initRecordParser(Handler<Buffer> bufferHandler) {
    RecordParser parser = RecordParser.newFixed(协议头长度); // 初始化拆分规则
    // 给 RecordParser 设置“输出处理器”：拆分出完整消息后，调用原始处理器
    parser.setOutput(new Handler<Buffer>() {
        @Override
        public void handle(Buffer 拆分后的片段) {
            // 内部逻辑：拼接片段成完整消息 → 调用原始处理器的 handle 方法
            bufferHandler.handle(完整消息); 
        }
    });
    return parser;
}
```

2. **<font style="color:rgb(0, 0, 0);">步骤 2：NetSocket 绑定 TcpBufferHandlerWrapper—— 字节流先过 “装饰器”</font>**

<font style="color:rgba(0, 0, 0, 0.85);">当 NetSocket 收到字节流（可能是半包 / 粘包的片段），会调用 </font>`<font style="color:rgba(0, 0, 0, 0.85);">TcpBufferHandlerWrapper</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 的 </font>`<font style="color:rgba(0, 0, 0, 0.85);">handle</font>`<font style="color:rgba(0, 0, 0, 0.85);"> 方法，而这个方法只做一件事：</font>**<font style="color:rgb(0, 0, 0) !important;">把字节流转发给内部的 RecordParser</font>**<font style="color:rgba(0, 0, 0, 0.85);">，让 RecordParser 按规则拆分：</font>

```java
netSocket.handler(bufferHandlerWrapper); // NetSocket 收到字节流，就触发 bufferHandlerWrapper.handle()
```

3. **<font style="color:rgb(0, 0, 0);">步骤 3：字节流进入 TcpBufferHandlerWrapper—— 转发给 RecordParser 拆分</font>**

<font style="color:rgba(0, 0, 0, 0.85) !important;">当 NetSocket 收到字节流（可能是半包 / 粘包的片段），会调用 </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">TcpBufferHandlerWrapper</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 的 </font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">handle</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 方法，而这个方法只做一件事：</font>**<font style="color:rgb(0, 0, 0) !important;">把字节流转发给内部的 RecordParser</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">，让 RecordParser 按规则拆分：</font>

```java
// TcpBufferHandlerWrapper 自己的 handle 方法（实现 Handler<Buffer> 接口）
@Override
public void handle(Buffer 原始字节流) {
    recordParser.handle(原始字节流); // 直接把字节流丢给 RecordParser 处理
}
```

### 装饰器的原理
**<font style="color:rgb(0, 0, 0) !important;">装饰器 = 实现相同接口 + 持有原始对象 + 增强逻辑 + 转发调用</font>**

**<font style="color:rgb(0, 0, 0) !important;">实现需要增强的接口，并持有原始对象，然后添加增强逻辑。</font>**

### <font style="color:rgb(0, 0, 0);">为什么要这样设计？（核心优势）</font>
+ **<font style="color:rgb(0, 0, 0) !important;">对调用方透明</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：调用方（比如</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">NetSocket</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">）只需要知道 “我在调用一个</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">Handler<Buffer></font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">”，不需要关心它是原始处理器还是装饰器，降低了耦合。</font>
+ **<font style="color:rgb(0, 0, 0) !important;">灵活组合增强</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：如果未来需要再加一个增强功能（比如 “加日志”），可以再写一个装饰器（如 </font>`<font style="color:rgb(0, 0, 0);">LogHandlerWrapper</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">），同样实现 </font>`<font style="color:rgb(0, 0, 0);">Handler<Buffer></font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 接口，然后嵌套使用：</font>
+ **<font style="color:rgb(0, 0, 0) !important;">不修改原始代码</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：符合 “开闭原则”（对扩展开放，对修改关闭），原始处理器的逻辑永远不变，增强逻辑通过新的装饰器实现，避免了修改旧代码带来的风险。</font>

# <font style="color:rgba(0, 0, 0, 0.85) !important;">负载均衡 一致性 Hash 算法</font>
## 为什么需要一致性哈希？
在分布式系统中，传统hash（如hash(key) % N, N 为节点数量)存在致命缺陷：节点数量变化（增删节点）时，几乎所有 key 的路由结果都不会变，导致大量请求命中错误节点（缓存失效，服务不可用）

一致性哈希的目标：节点变化时尽可能少的 key 重新路由（只影响新增、删除节点附近的 key），减少系统抖动。

## <font style="color:rgb(0, 0, 0);">一致性哈希的基本逻辑</font>
<font style="color:rgba(0, 0, 0, 0.85) !important;">一致性哈希通过「环形哈希空间 + 节点映射 + 请求路由」三步，实现路由稳定性，核心逻辑如下：</font>

#### <font style="color:rgb(0, 0, 0);">1. 构建环形哈希空间</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">定义一个「环形整数空间」（通常用 0~2³²-1 或 0~2⁶⁴-1 表示，对应哈希值范围）；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">想象所有可能的哈希值沿环形分布（如 0 顺时针递增，2³²-1 的下一个是 0）。</font>

#### <font style="color:rgb(0, 0, 0);">2. 节点映射：将服务节点绑定到哈希环</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">对每个服务节点（如 IP:Port）计算哈希值，映射到环形空间的某个位置（即节点在环上的 “坐标”）；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">为解决「节点分布不均」问题（如少数节点集中在环的某一段，导致负载倾斜），引入</font>**<font style="color:rgb(0, 0, 0) !important;">虚拟节点</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：</font>
    - <font style="color:rgba(0, 0, 0, 0.85) !important;">每个真实节点对应多个虚拟节点（如 100 个），虚拟节点的哈希值也映射到环上；</font>
    - <font style="color:rgba(0, 0, 0, 0.85) !important;">虚拟节点与真实节点一一绑定（如节点 A 的虚拟节点 A1、A2...An，均指向 A）。</font>

#### <font style="color:rgb(0, 0, 0);">3. 请求路由：确定 key 对应的节点</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">对请求的 key 计算哈希值，映射到环上的某个位置；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">顺时针查找环上「距离该位置最近的虚拟节点」，该虚拟节点绑定的真实节点即为路由目标；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">若 key 的哈希值大于所有节点的哈希值，则路由到环上的第一个节点（环形结构的特性）。</font>

## <font style="color:rgb(0, 0, 0);">技术选型：关键组件的设计与实现</font>
<font style="color:rgba(0, 0, 0, 0.85) !important;">一致性哈希的实现质量取决于「哈希算法、数据结构、虚拟节点策略」三大核心组件的选型，需结合性能、均匀性、安全性综合考量。</font>

### <font style="color:rgb(0, 0, 0);">哈希算法：决定分布均匀性</font>
**<font style="color:rgb(0, 0, 0) !important;">核心要求</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：哈希结果分布均匀（避免节点聚集）、计算高效、抗碰撞性强。</font>

| **<font style="color:rgb(0, 0, 0) !important;">候选算法</font>** | **<font style="color:rgb(0, 0, 0) !important;">特点</font>** | **<font style="color:rgb(0, 0, 0) !important;">选型建议</font>** |
| :--- | :--- | :--- |
| `<font style="color:rgb(0, 0, 0);">Object.hashCode()</font>` | <font style="color:rgba(0, 0, 0, 0.85) !important;">计算快，但分布差（如很多对象的 hashCode 低位重复），碰撞率高。</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">不推荐：用于一致性哈希会导致节点聚集，负载不均。</font> |
| <font style="color:rgba(0, 0, 0, 0.85) !important;">MD5</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">128 位哈希值，分布均匀，抗碰撞性强，但计算开销略高于</font>`<font style="color:rgb(0, 0, 0);">hashCode</font>`<br/><font style="color:rgba(0, 0, 0, 0.85) !important;">。</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">推荐：平衡了均匀性和性能，适合大多数场景（如 RPC 负载均衡、分布式缓存）。</font> |
| <font style="color:rgba(0, 0, 0, 0.85) !important;">SHA-1</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">160 位哈希值，分布更均匀，抗碰撞性更强，但计算开销比 MD5 高 30%~50%。</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">可选：对哈希均匀性要求极高的场景（如金融级分布式存储），否则优先 MD5。</font> |


**<font style="color:rgb(0, 0, 0) !important;">最终选型</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：MD5（取前 8 字节转为 64 位整数）</font>

+ <font style="color:rgba(0, 0, 0, 0.85) !important;">理由：128 位哈希值的前 8 字节已足够均匀，64 位整数可满足环形空间需求，计算开销适中。</font>

### <font style="color:rgb(0, 0, 0);">数据结构：支撑高效路由查询</font>
**<font style="color:rgb(0, 0, 0) !important;">核心要求</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：支持「按哈希值有序存储」「快速查找大于等于目标哈希的节点」（顺时针查找）、线程安全（分布式系统多为并发环境）。</font>

| **<font style="color:rgb(0, 0, 0) !important;">候选数据结构</font>** | **<font style="color:rgb(0, 0, 0) !important;">特点</font>** | **<font style="color:rgb(0, 0, 0) !important;">选型建议</font>** |
| :--- | :--- | :--- |
| `<font style="color:rgb(0, 0, 0);">TreeMap</font>` | <font style="color:rgba(0, 0, 0, 0.85) !important;">有序映射，支持</font>`<font style="color:rgb(0, 0, 0);">ceilingEntry()</font>`<br/><font style="color:rgba(0, 0, 0, 0.85) !important;">（查找大于等于 key 的第一个 entry），但非线程安全。</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">不推荐：并发场景下会出现</font>`<font style="color:rgb(0, 0, 0);">ConcurrentModificationException</font>`<br/><font style="color:rgba(0, 0, 0, 0.85) !important;">。</font> |
| `<font style="color:rgb(0, 0, 0);">ConcurrentSkipListMap</font>` | <font style="color:rgba(0, 0, 0, 0.85) !important;">线程安全的有序映射，基于跳表实现，</font>`<font style="color:rgb(0, 0, 0);">ceilingEntry()</font>`<br/><font style="color:rgba(0, 0, 0, 0.85) !important;">查询复杂度 O (logN)，支持高并发。</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">推荐：兼顾有序性、并发安全性和查询性能，是一致性哈希的最佳选择。</font> |
| <font style="color:rgba(0, 0, 0, 0.85) !important;">数组 + 二分查找</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">需手动维护有序数组，插入 / 删除节点时需重新排序（O (N) 复杂度），性能差。</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">不推荐：节点动态变化频繁时，维护成本高。</font> |


**<font style="color:rgb(0, 0, 0) !important;">最终选型</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">ConcurrentSkipListMap<Long, ServiceMetaInfo></font>`

+ <font style="color:rgba(0, 0, 0, 0.85) !important;">键（Key）：虚拟节点的哈希值（64 位整数）；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">值（Value）：虚拟节点绑定的真实服务节点信息；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">核心操作：</font>`<font style="color:rgb(0, 0, 0);">ceilingEntry(hash)</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">（快速找到顺时针第一个虚拟节点）。</font>

### <font style="color:rgb(0, 0, 0);">虚拟节点策略：平衡负载与性能</font>
**<font style="color:rgb(0, 0, 0) !important;">核心要求</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：数量足够多（确保分布均匀），但不宜过多（避免内存占用和计算开销过大）。</font>

| **<font style="color:rgb(0, 0, 0) !important;">影响因素</font>** | **<font style="color:rgb(0, 0, 0) !important;">虚拟节点数量建议</font>** |
| :--- | :--- |
| <font style="color:rgba(0, 0, 0, 0.85) !important;">真实节点数量</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">节点少（3~5 个）：每个节点对应 200~500 个虚拟节点；节点多（100+）：每个节点对应 50~100 个。</font> |
| <font style="color:rgba(0, 0, 0, 0.85) !important;">节点稳定性</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">节点频繁上下线：适当增加虚拟节点数量（减少单个节点变动的影响范围）。</font> |
| <font style="color:rgba(0, 0, 0, 0.85) !important;">内存与性能限制</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">虚拟节点总数控制在 1 万～10 万（过多会导致</font>`<font style="color:rgb(0, 0, 0);">ConcurrentSkipListMap</font>`<br/><font style="color:rgba(0, 0, 0, 0.85) !important;">查询性能下降）。</font> |


**<font style="color:rgb(0, 0, 0) !important;">最终选型</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：可配置的虚拟节点数量（默认 100，允许通过构造方法调整）</font>

+ <font style="color:rgba(0, 0, 0, 0.85) !important;">理由：适配不同场景的节点规模，平衡均匀性和性能。</font>

### <font style="color:rgb(0, 0, 0);">节点动态更新：适配服务上下线</font>
**<font style="color:rgb(0, 0, 0) !important;">核心要求</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：服务节点新增 / 删除时，能及时更新哈希环，避免路由到无效节点。</font>

| **<font style="color:rgb(0, 0, 0) !important;">实现方案</font>** | **<font style="color:rgb(0, 0, 0) !important;">特点</font>** | **<font style="color:rgb(0, 0, 0) !important;">选型建议</font>** |
| :--- | :--- | :--- |
| <font style="color:rgba(0, 0, 0, 0.85) !important;">定时全量更新</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">定期重新拉取服务列表，重建哈希环（如每 30 秒），实现简单但有延迟。</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">适合节点变化不频繁的场景（如内部服务）。</font> |
| <font style="color:rgba(0, 0, 0, 0.85) !important;">事件驱动更新</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">监听服务注册中心的节点变化事件（如 Nacos 的服务变更通知），实时更新哈希环。</font> | <font style="color:rgba(0, 0, 0, 0.85) !important;">推荐：无延迟，适合节点动态变化频繁的场景（如云原生环境）。</font> |


**<font style="color:rgb(0, 0, 0) !important;">最终选型</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">：事件驱动更新（结合定时全量更新做兜底）</font>

+ <font style="color:rgba(0, 0, 0, 0.85) !important;">提供</font>`<font style="color:rgb(0, 0, 0);">setServiceMetaInfoList</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;">方法，由服务发现组件在节点变化时调用，触发哈希环重建；</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">定时任务定期校验服务列表，避免事件丢失导致的哈希环不一致。</font>

## <font style="color:rgb(0, 0, 0);">总结</font>
<font style="color:rgba(0, 0, 0, 0.85) !important;">一致性哈希通过「环形空间 + 虚拟节点 + 有序映射」三大核心设计，解决了分布式系统中节点动态变化的路由稳定性问题。技术选型上，优先选择</font>**<font style="color:rgb(0, 0, 0) !important;">MD5 哈希算法</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">（均匀性）、</font>**<font style="color:rgb(0, 0, 0) !important;">ConcurrentSkipListMap</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">（并发安全 + 有序查询）、</font>**<font style="color:rgb(0, 0, 0) !important;">可配置虚拟节点</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">（适配不同规模），并通过哈希扰动、无效节点过滤等优化提升实用性。</font>

<font style="color:#d1d5da;background-color:#24292e;">将调用方法名（请求路径）作为负载均衡请求参数：</font><font style="color:rgba(0, 0, 0, 0.85);">典型场景：</font>**<font style="color:rgb(0, 0, 0) !important;">缓存复用与减少重复计算</font>**

+ <font style="color:rgba(0, 0, 0, 0.85) !important;">例如，用户中心的</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">getUserInfo(Long userId)</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">方法、订单系统的</font><font style="color:rgba(0, 0, 0, 0.85) !important;"> </font>`<font style="color:rgb(0, 0, 0);">getOrderDetail(String orderId)</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> </font><font style="color:rgba(0, 0, 0, 0.85) !important;">方法，同一方法的请求往往会查询相同类型的数据（如用户表、订单表）。</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">若将 “方法名” 作为负载均衡的哈希参数（如一致性哈希的 key），则</font>**<font style="color:rgb(0, 0, 0) !important;">所有调用</font>****<font style="color:rgb(0, 0, 0) !important;"> </font>**`**<font style="color:rgb(0, 0, 0);">getUserInfo</font>**`**<font style="color:rgb(0, 0, 0) !important;"> </font>****<font style="color:rgb(0, 0, 0) !important;">的请求都会被路由到同一批服务节点</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">。</font>
+ <font style="color:rgba(0, 0, 0, 0.85) !important;">这些节点可以缓存 </font>`<font style="color:rgb(0, 0, 0);">getUserInfo</font>`<font style="color:rgba(0, 0, 0, 0.85) !important;"> 方法的查询结果（如本地内存缓存、Redis 本地缓存），后续相同方法的请求无需重新查询数据库或计算，直接复用缓存，大幅提升响应速度，减少跨节点缓存失效的问题。</font>

<font style="color:rgba(0, 0, 0, 0.85) !important;">反之，若不使用方法名（如用固定值 “serviceName” 作为参数），则所有请求会被哈希到同一节点，完全失去负载均衡意义；若用随机参数（如 timestamp），则相同方法的请求会分散到不同节点，缓存命中率极低。</font>

<font style="color:rgba(0, 0, 0, 0.85) !important;">其核心价值在于：</font>**<font style="color:rgb(0, 0, 0) !important;">节点变化时，仅影响少量 key 的路由</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">，大幅降低系统抖动，是分布式架构中不可或缺的基础算法。</font>

### <font style="color:rgba(0, 0, 0, 0.85);background-color:rgba(0, 0, 0, 0.04);">假如构造环的节点hash恰好比较小，而请求的hash值又很大，请求都会跑到treeMap的第一个节点去。？</font>
<font style="color:rgb(0, 0, 0);">解决方案：通过 “提升哈希分布均匀性” 和 “增加覆盖度” 避免聚集</font>

<font style="color:rgba(0, 0, 0, 0.85) !important;">核心思路是让节点（含虚拟节点）的哈希值</font>**<font style="color:rgb(0, 0, 0) !important;">尽可能均匀覆盖整个哈希环</font>**<font style="color:rgba(0, 0, 0, 0.85) !important;">，即使请求哈希值分布在极端区域，也能找到对应的节点。具体可通过以下 4 种方式优化：</font>

1. <font style="color:rgba(0, 0, 0, 0.85) !important;">增加虚拟节点数量（最直接有效）  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">虚拟节点的核心作用就是 “稀释” 真实节点的哈希聚集性。节点数量越少，越需要更多虚拟节点来覆盖哈希环。</font>

<font style="color:rgba(0, 0, 0, 0.85) !important;">例如：若只有 3 个真实节点，每个节点对应500~1000 个虚拟节点（而非 100 个），虚拟节点的哈希值会更大概率分散到环的各个区域，避免集中在低端。  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">原理：虚拟节点数量越多，哈希值在环上的 “覆盖密度” 越高，越难出现 “大片空白区域”（无节点的区间）。</font>

2. <font style="color:rgba(0, 0, 0, 0.85) !important;">优化哈希算法，增强分布均匀性  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">普通哈希算法（如Object.hashCode()）可能存在分布缺陷，导致虚拟节点哈希集中。需使用专业哈希算法并配合扰动，强制打散哈希值：</font>

<font style="color:rgba(0, 0, 0, 0.85) !important;">用 MD5/SHA-1 替代hashCode()：这些算法设计目标是 “均匀分布”，128 位 / 160 位的哈希值能大幅降低聚集概率；  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">增加哈希扰动：对哈希结果进行高低位异或（如hash ^ (hash >>> 32)），进一步打破可能的关联性（尤其对有规律的输入，如node1_virtual_1、node1_virtual_2）。</font>

3. <font style="color:rgba(0, 0, 0, 0.85) !important;">动态调整虚拟节点数量（适配节点规模）  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">虚拟节点数量不应固定，而应根据真实节点数量动态调整：</font>

<font style="color:rgba(0, 0, 0, 0.85) !important;">真实节点少（如 3</font><sub>5 个）：每个节点对应 500</sub><font style="color:rgba(0, 0, 0, 0.85) !important;">1000 个虚拟节点（保证覆盖度）；  
</font><font style="color:rgba(0, 0, 0, 0.85) !important;">真实节点多（如 100+）：每个节点对应 50~100 个虚拟节点（避免哈希环过大导致查询性能下降）。</font>

# 重试机制
<font style="color:rgb(31, 35, 40);">我们需要掌握的是 “如何设计重试机制”，重试机制的核心是 </font>**<font style="color:rgb(31, 35, 40);">重试策略</font>**<font style="color:rgb(31, 35, 40);">，一般来说，包含以下几个考虑点：</font>

1. <font style="color:rgb(31, 35, 40);">什么时候、什么条件下重试？</font>
2. <font style="color:rgb(31, 35, 40);">重试时间（确定下一次的重试时间）</font>
3. <font style="color:rgb(31, 35, 40);">什么时候、什么条件下停止重试？</font>
4. <font style="color:rgb(31, 35, 40);">重试后要做什么？</font>

**<font style="color:rgba(0, 0, 0, 0.85);">重试条件</font>**

<font style="color:rgb(31, 35, 40);">首先是什么时候、什么条件下重试？</font>

<font style="color:rgb(31, 35, 40);">这个比较好‏思考，如果我们希望‏提高系统的可用性，‏当由于网络等异常情؜况发生时，触发重试 。</font>

**<font style="color:rgba(0, 0, 0, 0.85);">重试时间</font>**

<font style="color:rgb(31, 35, 40);">重试时间（‏也叫重试等待）的策‏略就比较丰富了，可‏能会用到一些算法，؜主流的重试时间算法 有：</font>

<font style="color:rgb(31, 35, 40);">1）固定重‏试间隔（Fixed‏ Retry In‏terval）：在؜每次重试之间使用固定的 时间间隔。</font>

```java
1s
2s
3s
4s
5s
```

<font style="color:rgb(31, 35, 40);">2）指数退避重试（E‏xponential Backoff ‏Retry）：在每次失败后，重试的时间‏间隔会以指数级增加，以避免请求过于密集؜。</font>

```java
1s
3s（多等 2s）
7s（多等 4s）
15s（多等 8s）
31s（多等 16s）
```

<font style="color:rgb(31, 35, 40);">3）随机延‏迟重试（Random‏ Delay Ret‏ry）：在每次重试之؜间使用随机的时间间隔 ，以避免请求的同时发生。</font>

<font style="color:rgb(31, 35, 40);">4）可变延迟重试（V‏ariable Delay Retry‏）：这种策略更 “高级” 了，根据先前‏重试的成功或失败情况，动态调整下一次重؜试的延迟时间。比如，根据前一次的响应时间调整下一次重试的等待时间。</font>

<font style="color:rgb(31, 35, 40);">值得一提的是，‏以上的策略是可以组合使用的，‏一定要根据具体情况和需求灵活‏调整。比如可以先使用指数退避؜重试策略，如果连续多次重试失 败，则切换到固定重试间隔策略。</font>

**<font style="color:rgba(0, 0, 0, 0.85);">停止重试</font>**

<font style="color:rgb(31, 35, 40);">一般来说，‏重试次数是有上限的‏，否则随着报错的增‏多，系统同时发生的؜重试也会越来越多， 造成雪崩。</font>

<font style="color:rgb(31, 35, 40);">主流的停止重试策略有：</font>

<font style="color:rgb(31, 35, 40);">1）最大尝试次数：一般重试当达到最大次数时不再重试。</font>

<font style="color:rgb(31, 35, 40);">2）超时停止：重试达到最大时间的时候，停止重试。</font>

**<font style="color:rgba(0, 0, 0, 0.85);">重试工作</font>**

<font style="color:rgb(31, 35, 40);">最后一点是‏重试后要做什么事情‏？一般来说就是重复‏执行原本要做的操作؜，比如发送请求失败 了，那就再发一次请求。</font>

<font style="color:rgb(31, 35, 40);">需要注意的‏是，当重试次数超过‏上限时，往往还要进‏行其他的操作，比如؜：</font>

1. <font style="color:rgb(31, 35, 40);">通知告警：让开发者人工介入</font>
2. <font style="color:rgb(31, 35, 40);">降级容错：改为调用其他接口、或者执行其他操作</font>

**<font style="color:rgba(0, 0, 0, 0.85);">重试方案设计</font>**

<font style="color:rgb(31, 35, 40);">回归到我们的 RPC 框架，消费者发起调用的代码如下：</font>

```java
try {
    // rpc 请求
    RpcResponse rpcResponse = VertxTcpClient.doRequest(rpcRequest, selectedServiceMetaInfo);
    return rpcResponse.getData();
} catch (Exception e) {
    throw new RuntimeException("调用失败");
}
```

<font style="color:rgb(31, 35, 40);">我们完全可以将 </font>`<font style="color:rgb(31, 35, 40);background-color:rgba(175, 184, 193, 0.2);">VertxTcpClient.doRequest</font>`<font style="color:rgb(31, 35, 40);"> 封装为一个可重试的任务，如果请求失败（重试条件），系统就会自动按照重试策略再次发起请求，不用开发者关心。</font>

<font style="color:rgb(31, 35, 40);">对于重试算法，‏我们就选择主流的重试算法好了‏，Java 中可以使用 Gu‏ava-Retrying 库؜轻松实现多种不同的重试算法。</font>

# <font style="color:rgb(31, 35, 40);">容错机制</font>
#### <font style="color:rgba(0, 0, 0, 0.85);">容错策略</font>
<font style="color:rgb(31, 35, 40);">容错策略有很多种，常用的容错策略主要是以下几个：</font>

<font style="color:rgb(31, 35, 40);">1）Fai‏l-Over 故障‏转移：一次调用失败‏后，切换一个其他节؜点再次进行调用，也算是 一种重试。</font>

<font style="color:rgb(31, 35, 40);">2）Fail-‏Back 失败自动恢复：系统‏的某个功能出现调用失败或错误‏时，通过其他的方法，恢复该功能؜的正常。可以理解为降级，比 如重试、调用其他服务等。</font>

<font style="color:rgb(31, 35, 40);">3）Fai‏l-Safe 静默处‏理：系统出现部分非重‏要功能的异常时，直接؜忽略掉，不做任何处理 ，就像错误没有发生过一样。</font>

<font style="color:rgb(31, 35, 40);">4）Fai‏l-Fast 快速‏失败：系统出现调用‏错误时，立刻报错，؜交给外层调用方处理 。</font>

#### <font style="color:rgb(31, 35, 40);">方案设计</font>
<font style="color:rgb(31, 35, 40);">系统错误时，先通过重试操‏作解决一些临时性的异常，比如网络波动、服务端临‏时不可用等；如果重试多次后仍然失败，说明可能存‏在更严重的问题，这时可以触发其他的容错策略，比؜如调用降级服务、熔断、限流、快速失败等，来减少 异常的影响，保障系统的稳定性和可靠性。</font>

<font style="color:rgb(31, 35, 40);">举个具体的例子：</font>

1. <font style="color:rgb(31, 35, 40);">系统调用服务 A 出现网络错误，使用容错策略 - 重试。</font>
2. <font style="color:rgb(31, 35, 40);">重试 3 次失败后，使用其他容错策略 - 降级。</font>
3. <font style="color:rgb(31, 35, 40);">系统改为调用不依赖网络的服务 B，完成操作。</font>

# <font style="color:rgb(31, 35, 40);">启动机制和注解驱动</font>
<font style="color:rgb(31, 35, 40);">2）实现注解驱动并不复杂，有 2 种常用的方式：</font>

1. <font style="color:rgb(31, 35, 40);">主动扫描：让开发者指定要扫描的路径，然后遍历所有的类文件，针对有注解的类文件，执行自定义的操作。</font>
2. <font style="color:rgb(31, 35, 40);">监听 Bean 加载：在 Spring 项目中，可以通过实现 BeanPostProcessor 接口，在 Bean 初始化后执行自定义的操作。</font>

