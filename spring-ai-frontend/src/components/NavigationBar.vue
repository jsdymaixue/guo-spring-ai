<template>
  <nav class="navbar">
    <div class="navbar-container">
      <div class="navbar-brand">
        <div class="brand-logo">🤖</div>
        <div class="brand-text">
          <h2>AI分析系统</h2>
          <p class="brand-subtitle">智能助力学习与工作</p>
        </div>
      </div>
      
      <ul class="navbar-menu" v-if="!isMobile">
        <li 
          v-for="item in navItems" 
          :key="item.id"
          :class="{ 'active': activeNav === item.id }"
          @click="navigateTo(item.id)"
        >
          <span class="nav-icon">{{ item.icon }}</span>
          <span class="nav-label">{{ item.label }}</span>
          <span class="nav-indicator"></span>
        </li>
      </ul>
      
      <button 
        class="navbar-toggle" 
        v-else
        @click="mobileMenuOpen = !mobileMenuOpen"
      >
        <span class="toggle-icon">{{ mobileMenuOpen ? '✕' : '☰' }}</span>
      </button>
    </div>
    
    <transition name="slide-down">
      <ul class="mobile-menu" v-if="isMobile && mobileMenuOpen">
        <li 
          v-for="item in navItems" 
          :key="item.id"
          :class="{ 'active': activeNav === item.id }"
          @click="navigateTo(item.id)"
        >
          <span class="nav-icon">{{ item.icon }}</span>
          <span class="nav-label">{{ item.label }}</span>
        </li>
      </ul>
    </transition>
  </nav>
</template>

<script>
export default {
  name: 'NavigationBar',
  data() {
    return {
      mobileMenuOpen: false,
      activeNav: 'resume',
      isMobile: false
    };
  },
  computed: {
    navItems() {
      return [
        { id: 'resume', label: '简历分析', icon: '📄', component: 'ResumeEvaluator' },
        { id: 'exam', label: '试卷生成', icon: '📝', component: 'ExamGenerator' },
        { id: 'career', label: '职业规划', icon: '🎯', component: 'CareerPlanner' },
        { id: 'skill', label: '技能评估', icon: '📊', component: 'SkillAssessor' },
        { id: 'interview', label: '面试准备', icon: '💬', component: 'InterviewPrep' },
        { id: 'analytics', label: '数据分析', icon: '📈', component: 'AiAnalysis' }
      ];
    }
  },
  mounted() {
    this.checkScreenSize();
    window.addEventListener('resize', this.checkScreenSize);
    this.restoreNavState();
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.checkScreenSize);
  },
  methods: {
    checkScreenSize() {
      this.isMobile = window.innerWidth < 768;
      if (!this.isMobile) {
        this.mobileMenuOpen = false;
      }
    },
    navigateTo(navId) {
      this.activeNav = navId;
      this.mobileMenuOpen = false;
      this.saveNavState();
      this.$emit('navigate', navId);
    },
    saveNavState() {
      localStorage.setItem('activeNav', this.activeNav);
    },
    restoreNavState() {
      const savedNav = localStorage.getItem('activeNav');
      if (savedNav) {
        this.activeNav = savedNav;
        this.$emit('navigate', savedNav);
      }
    }
  }
};
</script>

<style scoped>
.navbar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.3);
  position: sticky;
  top: 0;
  z-index: 1000;
  padding: 0;
}

.navbar-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
  max-width: 1400px;
  margin: 0 auto;
  height: 70px;
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
}

.brand-logo {
  font-size: 2rem;
  animation: bounce 2s ease-in-out infinite;
}

.brand-text {
  display: flex;
  flex-direction: column;
}

.brand-text h2 {
  margin: 0;
  font-size: 1.3rem;
  font-weight: 700;
  color: white;
  letter-spacing: -0.02em;
}

.brand-subtitle {
  margin: 0;
  font-size: 0.75rem;
  color: rgba(255, 255, 255, 0.8);
}

.navbar-menu {
  display: flex;
  list-style: none;
  gap: 8px;
  margin: 0;
  padding: 0;
}

.navbar-menu li {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  color: rgba(255, 255, 255, 0.9);
  font-weight: 500;
  font-size: 0.95rem;
}

.navbar-menu li:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
}

.navbar-menu li.active {
  background: rgba(255, 255, 255, 0.25);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.navbar-menu li.active .nav-indicator {
  position: absolute;
  bottom: -4px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: white;
  border-radius: 3px;
}

.nav-icon {
  font-size: 1.1rem;
}

.nav-label {
  white-space: nowrap;
}

.navbar-toggle {
  background: rgba(255, 255, 255, 0.15);
  border: none;
  color: white;
  font-size: 1.5rem;
  cursor: pointer;
  padding: 10px 15px;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.navbar-toggle:hover {
  background: rgba(255, 255, 255, 0.25);
}

.toggle-icon {
  font-size: 1.2rem;
  font-weight: 300;
}

.mobile-menu {
  list-style: none;
  padding: 16px 24px;
  background: rgba(50, 50, 80, 0.98);
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.mobile-menu li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 500;
}

.mobile-menu li:hover {
  background: rgba(255, 255, 255, 0.1);
}

.mobile-menu li.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.5) 0%, rgba(118, 75, 162, 0.5) 100%);
}

.slide-down-enter-active,
.slide-down-leave-active {
  transition: all 0.3s ease;
}

.slide-down-enter-from,
.slide-down-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-5px);
  }
}

@media (max-width: 768px) {
  .navbar-container {
    padding: 0 1rem;
    height: 65px;
  }
  
  .brand-text h2 {
    font-size: 1.1rem;
  }
  
  .brand-subtitle {
    display: none;
  }
  
  .navbar-menu {
    display: none;
  }
}

@media (max-width: 480px) {
  .navbar-container {
    height: 60px;
  }
  
  .brand-logo {
    font-size: 1.5rem;
  }
  
  .brand-text h2 {
    font-size: 1rem;
  }
  
  .mobile-menu {
    padding: 12px 16px;
  }
  
  .mobile-menu li {
    padding: 12px 16px;
    font-size: 0.9rem;
  }
}
</style>