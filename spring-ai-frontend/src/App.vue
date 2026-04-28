<template>
  <div class="app-container">
    <NavigationBar @navigate="handleNavigation" />

    <main class="app-main">
      <component :is="currentComponent" />
    </main>

    <footer class="app-footer">
      <p>© 2026 AI分析系统</p>
    </footer>
  </div>
</template>

<script>
import NavigationBar from './components/NavigationBar.vue';
import ResumeEvaluator from './components/ResumeEvaluator.vue';
import AiAnalysis from './components/AiAnalysis.vue';
import ExamGenerator from './components/ExamGenerator.vue';

export default {
  name: 'App',
  components: {
    NavigationBar,
    ResumeEvaluator,
    AiAnalysis,
    ExamGenerator
  },
  data() {
    return {
      currentComponent: 'ResumeEvaluator'
    };
  },
  methods: {
    handleNavigation(navId) {
      // 根据导航ID切换组件
      const componentMap = {
        'resume': 'ResumeEvaluator',
        'exam': 'ExamGenerator',
        'analytics': 'AiAnalysis',
        'career': 'ResumeEvaluator',  // 暂时使用ResumeEvaluator作为占位
        'skill': 'ResumeEvaluator',   // 暂时使用ResumeEvaluator作为占位
        'interview': 'ResumeEvaluator' // 暂时使用ResumeEvaluator作为占位
      };
      
      this.currentComponent = componentMap[navId] || 'ResumeEvaluator';
    }
  }
};
</script>

<style scoped>
</style>