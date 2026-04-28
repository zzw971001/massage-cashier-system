<template>
  <el-container class="app-shell">
    <el-aside width="220px" class="sidebar">
      <div class="brand">
        <div class="brand-mark">收</div>
        <div>
          <div class="brand-name">按摩院收银</div>
          <div class="brand-sub">Cashier POS</div>
        </div>
      </div>
      <el-menu :default-active="$route.path" router background-color="#19212f" text-color="#b9c2d4" active-text-color="#ffffff">
        <el-menu-item index="/dashboard"><i class="el-icon-data-line"></i><span>营业概览</span></el-menu-item>
        <el-menu-item index="/cashier"><i class="el-icon-s-order"></i><span>收银开单</span></el-menu-item>
        <el-menu-item index="/orders"><i class="el-icon-document"></i><span>订单流水</span></el-menu-item>
        <el-menu-item index="/members"><i class="el-icon-user"></i><span>会员管理</span></el-menu-item>
        <el-menu-item index="/services"><i class="el-icon-menu"></i><span>项目管理</span></el-menu-item>
        <el-menu-item index="/rooms"><i class="el-icon-office-building"></i><span>房间管理</span></el-menu-item>
        <el-menu-item index="/technicians"><i class="el-icon-s-custom"></i><span>技师管理</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header height="64px" class="topbar">
        <div>
          <div class="page-title">{{ $route.meta.title }}</div>
          <div class="page-subtitle">门店收银、会员储值、房间技师状态统一处理</div>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style>
html, body, #app {
  height: 100%;
  margin: 0;
  background: #f3f5f8;
  color: #202938;
  font-family: Arial, "Microsoft YaHei", sans-serif;
}

.app-shell {
  min-height: 100%;
}

.sidebar {
  background: #19212f;
  color: #fff;
}

.brand {
  height: 72px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 18px;
}

.brand-mark {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: #28a07b;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
}

.brand-name {
  font-size: 16px;
  font-weight: 700;
}

.brand-sub {
  font-size: 12px;
  color: #8f9aaf;
  margin-top: 2px;
}

.topbar {
  background: #fff;
  border-bottom: 1px solid #e6e8ee;
  display: flex;
  align-items: center;
}

.page-title {
  font-size: 20px;
  font-weight: 700;
}

.page-subtitle {
  font-size: 12px;
  color: #7b8495;
  margin-top: 4px;
}

.toolbar {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 14px;
}

.panel {
  background: #fff;
  border: 1px solid #e6e8ee;
  border-radius: 8px;
  padding: 16px;
}

.money {
  color: #c45656;
  font-weight: 700;
}
</style>
