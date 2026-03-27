<h1>My Weather App</h1>


使用 Kotlin 和 Jetpack Compose 构建的 Android 应用。

用户可以通过自身定位或关注其他城市，来浏览天气信息——包括实时天气，近24小时天气和近15天天气。

<h1>Features</h1>


- 使用 Room 持久保存数据。
- 使用 Retrofit 请求网络 API。
- 使用 Proto DataStore 在本地保存偏好设置。
- 使用 Navigation Compose 组件实现多屏幕导航。
- 使用 Glance 创建 widget，实现小组件效果。
- 手动依赖注入。

<h1>屏幕截图</h1>  

<p>
  <img src="https://github.com/user-attachments/assets/f83f7000-325f-4fe8-9600-f35deb795b43" width="200"/>
  <img src="https://github.com/user-attachments/assets/b86810ec-4ed8-4832-9406-7ff7be15c72c" width="200"/>
  <img src="https://github.com/user-attachments/assets/105e0acd-a4ea-4cac-8a50-c379c63a244c" width="200"/>
  <img src="https://github.com/user-attachments/assets/33f819d5-86f2-4bc3-8ae7-c7b89cef9c99" width="200"/>
</p>


<h1>应用架构</h1>


应用通过单 Activity 架构 + 多 compose 页面 + Navigation 统一管理跳转实现，包含数据层和 UI 层。

数据层采用离线优先的模式，以本地数据存储作为单一可信数据源 (SSOT)，通过 Kotlin Flows 实现单向数据流动。

<img width="529" height="431" src="https://github.com/user-attachments/assets/363d4fcd-758d-4ecc-9072-ab6ef663b417" />


<h1>Testing</h1>
数据层Repository都被定义为接口，以便后续编写测试代码。
