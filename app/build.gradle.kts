android {
    compileSdk 34

    defaultConfig {
        applicationId "com.yourname.musicplayer"
        minSdk 21
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
                targetCompatibility JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.9.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'

    // 音乐播放相关
    implementation 'androidx.media:media:1.6.0'

    // 图片加载
    implementation 'com.github.bumptech.glide:glide:4.15.1'
    annotationProcessor 'com.github.bumptech.glide:compiler:4.15.1'

    // 权限处理
    implementation 'com.guolindev.permissionx:permissionx:1.7.1'

    // 圆形图片
    implementation 'de.hdodenhof:circleimageview:3.1.0'

    // 网络请求（可选，用于后续扩展）
    implementation 'com.squareup.okhttp3:okhttp:4.11.0'
}