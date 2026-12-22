<template>
  <AdminPage
    eyebrow="STARTER WORKBENCH"
    title="后台工作台示例"
    subtitle="基于 AdminPage + BentoGrid + AdminDataView 搭建的空白管理端骨架，可直接在此扩展业务模块"
  >
    <template #actions>
      <ResultChip :total="sampleRows.length" unit="个模块占位" />
    </template>

    <BentoGrid :cols="3" gap="16px" class="dashboard-metrics">
      <BentoTile surface="l0">
        <StatTile label="认证拦截" :value="1" suffix="JWT" subtext="JwtInterceptor + AuthUtils" :icon="ShieldCheck" />
      </BentoTile>
      <BentoTile surface="l0">
        <StatTile label="主题模式" :value="3" suffix="种" subtext="浅色 / 深色 / 跟随系统" :icon="Palette" />
      </BentoTile>
      <BentoTile surface="l0">
        <StatTile label="示例接口" :value="4" suffix="个" subtext="health + auth 最小闭环" :icon="Code2" />
      </BentoTile>
    </BentoGrid>

    <AdminDataView
      :data="sampleRows"
      :loading="false"
      empty-title="暂无数据"
      empty-description="请在此接入你的业务接口"
    >
      <template #table>
        <el-table :data="sampleRows" style="width: 100%">
          <el-table-column prop="module" label="预留模块" min-width="160" />
          <el-table-column prop="backend" label="后端扩展位置" min-width="240" />
          <el-table-column prop="frontend" label="前端扩展位置" min-width="240" />
        </el-table>
      </template>

      <template #card="{ item }">
        <div class="starter-row-card">
          <strong>{{ item.module }}</strong>
          <div>后端：{{ item.backend }}</div>
          <div>前端：{{ item.frontend }}</div>
        </div>
      </template>
    </AdminDataView>
  </AdminPage>
</template>

<script setup>
import { Code2, Palette, ShieldCheck } from 'lucide-vue-next'
import AdminPage from '@/components/backend/AdminPage.vue'
import AdminDataView from '@/components/backend/AdminDataView.vue'
import ResultChip from '@/components/backend/ResultChip.vue'
import BentoGrid from '@/components/ui/BentoGrid.vue'
import BentoTile from '@/components/ui/BentoTile.vue'
import StatTile from '@/components/ui/StatTile.vue'

const sampleRows = [
  { module: '业务模块示例（如馆藏目录）', backend: 'com.zhiyuan.library.controller / service / mapper', frontend: 'src/views/backend/ & src/views/frontend/' },
  { module: '系统配置与缓存', backend: 'config/RedisConfig + @Cacheable', frontend: 'src/store/ & src/utils/request.js' },
  { module: '主题与组件定制', backend: '—', frontend: 'src/assets/style/_tokens.scss & src/components/ui/' }
]
</script>

<style lang="scss" scoped>
.dashboard-metrics {
  margin-bottom: 20px;
}

.starter-row-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: var(--color-text-secondary);
}
</style>
