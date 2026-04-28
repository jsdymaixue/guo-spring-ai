<template>
  <div class="resume-evaluator">
    <div class="header">
      <div class="header-left">
        <h2>AI简历分析系统</h2>
        <p class="subtitle">上传简历文件，AI将自动解析、评估并打分</p>
      </div>
      <button class="analysis-btn" @click="uploadResume" :disabled="!selectedFile || isLoading">
        {{ isLoading ? 'AI分析中...' : '开始AI分析' }}
      </button>
    </div>
    
    <div class="main-content">
      <div class="left-panel">
        <div class="upload-section">
          <div class="file-upload">
            <input 
              type="file" 
              id="fileInput"
              ref="fileInput"
              @change="handleFileChange"
              accept=".pdf,.doc,.docx,.txt"
              class="file-input"
            />
            <label for="fileInput" class="file-label">
              <div class="icon">📄</div>
              <div class="text">
                <span v-if="!selectedFile">点击或拖拽文件到此处上传</span>
                <span v-else>{{ selectedFile.name }}</span>
              </div>
            </label>
          </div>
          
          <div class="job-description-section">
            <label for="jobDescription">岗位描述（可选）：</label>
            <textarea 
              id="jobDescription"
              v-model="jobDescription"
              placeholder="输入岗位描述，AI将根据岗位要求进行匹配度评估"
              class="job-description-input"
            ></textarea>
          </div>
        </div>
        
        <div v-if="evaluationResult" class="result-section">
          <div class="core-evaluation">
            <h3>核心评价</h3>
            <p class="evaluation-text">{{ evaluationResult.evaluationResult.overallComment }}</p>
          </div>
          
          <div class="score-section">
            <h3>综合评分</h3>
            <div class="total-score-card">
              <div class="score-circle">
                <span class="score-number">{{ evaluationResult.evaluationResult.totalScore.toFixed(0) }}</span>
                <span class="score-unit">分</span>
              </div>
              <div class="score-date">分析时间：{{ formatDate(new Date()) }}</div>
            </div>
          </div>
          
          <div class="dimensions-section">
            <h3>多维度评分</h3>
            <div class="radar-chart">
              <svg viewBox="0 0 200 200">
                <polygon 
                  :points="radarPolygonPoints" 
                  fill="rgba(52, 152, 219, 0.3)" 
                  stroke="#3498db" 
                  stroke-width="2"
                />
                <polygon 
                  :points="radarGridPoints(3)" 
                  fill="none" 
                  stroke="#ddd" 
                  stroke-width="1"
                />
                <polygon 
                  :points="radarGridPoints(2)" 
                  fill="none" 
                  stroke="#ddd" 
                  stroke-width="1"
                />
                <polygon 
                  :points="radarGridPoints(1)" 
                  fill="none" 
                  stroke="#ddd" 
                  stroke-width="1"
                />
                <line v-for="(dim, index) in dimensions" :key="'line-'+index"
                  x1="100" y1="100" 
                  :x2="radarPoint(index, 100).x" 
                  :y2="radarPoint(index, 100).y"
                  stroke="#ddd" stroke-width="1"
                />
                <text v-for="(dim, index) in dimensions" :key="'label-'+index"
                  :x="radarLabelPoint(index).x" 
                  :y="radarLabelPoint(index).y"
                  text-anchor="middle" fill="#666" font-size="12"
                >{{ dim.name }}</text>
              </svg>
            </div>
            <div class="dimension-list">
              <div v-for="(dim, index) in dimensions" :key="index" class="dimension-item">
                <span class="dimension-name">{{ dim.name }}</span>
                <span class="dimension-score">{{ dim.score.toFixed(0) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="right-panel">
        <div v-if="evaluationResult" class="details-section">
          <div class="advantages-section">
            <h3>优势亮点</h3>
            <div class="advantages-list">
              <div v-for="(advantage, index) in evaluationResult.evaluationResult.advantages" :key="index" 
                   class="advantage-item">
                <span class="advantage-badge">✓</span>
                <span class="advantage-text">{{ advantage }}</span>
              </div>
            </div>
          </div>
          
          <div class="suggestions-section">
            <h3>改进建议</h3>
            <div class="suggestions-list">
              <div v-for="(suggestion, index) in highPrioritySuggestions" :key="index" 
                   class="suggestion-item high-priority">
                <div class="suggestion-header">
                  <span class="priority-tag high">高优先级</span>
                  <span class="suggestion-title">{{ suggestion.title }}</span>
                </div>
                <p class="suggestion-detail">{{ suggestion.detail }}</p>
              </div>
              
              <div v-for="(suggestion, index) in mediumPrioritySuggestions" :key="index" 
                   class="suggestion-item medium-priority">
                <div class="suggestion-header">
                  <span class="priority-tag medium">中优先级</span>
                  <span class="suggestion-title">{{ suggestion.title }}</span>
                </div>
                <p class="suggestion-detail">{{ suggestion.detail }}</p>
              </div>
              
              <div v-for="(suggestion, index) in lowPrioritySuggestions" :key="index" 
                   class="suggestion-item low-priority">
                <div class="suggestion-header">
                  <span class="priority-tag low">低优先级</span>
                  <span class="suggestion-title">{{ suggestion.title }}</span>
                </div>
                <p class="suggestion-detail">{{ suggestion.detail }}</p>
              </div>
            </div>
          </div>
          
          <div class="basic-info-section">
            <h3>基本信息</h3>
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">姓名</span>
                <span class="info-value">{{ evaluationResult.name }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">工作年限</span>
                <span class="info-value">{{ evaluationResult.workExperienceYears }}年</span>
              </div>
              <div class="info-item">
                <span class="info-label">学历</span>
                <span class="info-value">{{ evaluationResult.education }}</span>
              </div>
            </div>
          </div>
          
          <div class="skills-section">
            <h3>技术技能</h3>
            <div class="skills-grid">
              <div v-for="(skills, category) in evaluationResult.skills" :key="category" class="skill-category">
                <h4>{{ getCategoryName(category) }}</h4>
                <div class="skill-tags">
                  <span v-for="skill in skills" :key="skill" class="skill-tag">
                    {{ skill }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div v-if="error" class="error-message">
      {{ error }}
      <button @click="error = null" class="error-close">×</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ResumeEvaluator',
  data() {
    return {
      selectedFile: null,
      jobDescription: '',
      isLoading: false,
      evaluationResult: null,
      error: null
    };
  },
  computed: {
    dimensions() {
      if (!this.evaluationResult || !this.evaluationResult.evaluationResult.dimensionScores) {
        return [];
      }
      const scores = this.evaluationResult.evaluationResult.dimensionScores;
      return [
        { name: '技术匹配度', score: scores['技术匹配度'] || 0 },
        { name: '工作经验', score: scores['工作经验'] || 0 },
        { name: '项目质量', score: scores['项目质量'] || 0 },
        { name: '技术深度', score: scores['技术深度'] || 0 },
        { name: '业务理解', score: scores['业务理解'] || 0 }
      ];
    },
    radarPolygonPoints() {
      return this.dimensions.map((dim, index) => {
        const point = this.radarPoint(index, dim.score);
        return `${point.x},${point.y}`;
      }).join(' ');
    },
    highPrioritySuggestions() {
      if (!this.evaluationResult || !this.evaluationResult.evaluationResult.suggestions) {
        return [];
      }
      return this.evaluationResult.evaluationResult.suggestions.filter(s => s.priority === '高');
    },
    mediumPrioritySuggestions() {
      if (!this.evaluationResult || !this.evaluationResult.evaluationResult.suggestions) {
        return [];
      }
      return this.evaluationResult.evaluationResult.suggestions.filter(s => s.priority === '中');
    },
    lowPrioritySuggestions() {
      if (!this.evaluationResult || !this.evaluationResult.evaluationResult.suggestions) {
        return [];
      }
      return this.evaluationResult.evaluationResult.suggestions.filter(s => s.priority === '低');
    }
  },
  methods: {
    handleFileChange(event) {
      const file = event.target.files[0];
      if (file) {
        this.selectedFile = file;
        this.error = null;
      }
    },
    async uploadResume() {
      if (!this.selectedFile) {
        this.error = '请选择要上传的简历文件';
        return;
      }
      
      this.isLoading = true;
      this.error = null;
      this.evaluationResult = null;
      
      try {
        const formData = new FormData();
        formData.append('file', this.selectedFile);
        if (this.jobDescription) {
          formData.append('jobDescription', this.jobDescription);
        }
        
        const response = await fetch('http://localhost:8080/api/resume/upload', {
          method: 'POST',
          body: formData
        });
        
        const result = await response.json();
        
        if (result.status === 'success') {
          this.evaluationResult = result.data;
        } else {
          this.error = result.message || '分析失败';
        }
      } catch (err) {
        this.error = '上传失败：' + err.message;
      } finally {
        this.isLoading = false;
      }
    },
    getCategoryName(category) {
      const categoryMap = {
        'language': '编程语言',
        'framework': '框架',
        'middleware': '中间件',
        'database': '数据库',
        'other': '其他技能'
      };
      return categoryMap[category] || category;
    },
    formatDate(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    },
    radarPoint(index, score) {
      const total = this.dimensions.length;
      const angle = (Math.PI * 2 * index) / total - Math.PI / 2;
      const radius = (score / 100) * 80;
      return {
        x: 100 + radius * Math.cos(angle),
        y: 100 + radius * Math.sin(angle)
      };
    },
    radarGridPoints(level) {
      const total = this.dimensions.length;
      const points = [];
      for (let i = 0; i < total; i++) {
        const angle = (Math.PI * 2 * i) / total - Math.PI / 2;
        const radius = (level / 3) * 80;
        points.push(`${100 + radius * Math.cos(angle)},${100 + radius * Math.sin(angle)}`);
      }
      return points.join(' ');
    },
    radarLabelPoint(index) {
      const total = this.dimensions.length;
      const angle = (Math.PI * 2 * index) / total - Math.PI / 2;
      const radius = 95;
      return {
        x: 100 + radius * Math.cos(angle),
        y: 100 + radius * Math.sin(angle) + 4
      };
    }
  }
};
</script>

<style scoped>
.resume-evaluator {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px 30px;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.header-left h2 {
  margin: 0;
  color: #333;
  font-size: 24px;
}

.header-left .subtitle {
  margin: 5px 0 0;
  color: #666;
  font-size: 14px;
}

.analysis-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.analysis-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.analysis-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.left-panel, .right-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.upload-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.file-upload {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 20px;
}

.file-upload:hover {
  border-color: #667eea;
  background: #f8f9ff;
}

.file-input {
  display: none;
}

.file-label {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
}

.icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.text {
  color: #666;
  font-size: 14px;
}

.job-description-section {
  margin-bottom: 20px;
}

.job-description-section label {
  display: block;
  margin-bottom: 8px;
  font-weight: bold;
  color: #333;
}

.job-description-input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  resize: vertical;
  min-height: 100px;
  font-size: 14px;
  box-sizing: border-box;
}

.result-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.core-evaluation {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.core-evaluation h3 {
  margin: 0 0 12px;
  color: #333;
  font-size: 16px;
  font-weight: bold;
}

.evaluation-text {
  margin: 0;
  color: #666;
  line-height: 1.6;
}

.score-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.score-section h3 {
  margin: 0 0 16px;
  color: #333;
  font-size: 16px;
  font-weight: bold;
}

.total-score-card {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.score-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.score-number {
  font-size: 48px;
  font-weight: bold;
  line-height: 1;
}

.score-unit {
  font-size: 14px;
  opacity: 0.9;
}

.score-date {
  margin-top: 12px;
  color: #999;
  font-size: 12px;
}

.dimensions-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.dimensions-section h3 {
  margin: 0 0 16px;
  color: #333;
  font-size: 16px;
  font-weight: bold;
}

.radar-chart {
  width: 100%;
  max-width: 200px;
  margin: 0 auto 16px;
}

.dimension-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dimension-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
}

.dimension-name {
  color: #666;
  font-size: 14px;
}

.dimension-score {
  color: #667eea;
  font-weight: bold;
  font-size: 14px;
}

.details-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.advantages-section,
.suggestions-section,
.basic-info-section,
.skills-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.advantages-section h3,
.suggestions-section h3,
.basic-info-section h3,
.skills-section h3 {
  margin: 0 0 16px;
  color: #333;
  font-size: 16px;
  font-weight: bold;
}

.advantages-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.advantage-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  background: #e8f5e9;
  border-radius: 8px;
}

.advantage-badge {
  width: 24px;
  height: 24px;
  background: #4caf50;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  flex-shrink: 0;
}

.advantage-text {
  color: #333;
  font-size: 14px;
  line-height: 1.5;
}

.suggestions-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.suggestion-item {
  padding: 16px;
  border-radius: 8px;
  border-left: 4px solid;
}

.suggestion-item.high-priority {
  background: #fff3e0;
  border-color: #ff9800;
}

.suggestion-item.medium-priority {
  background: #e3f2fd;
  border-color: #2196f3;
}

.suggestion-item.low-priority {
  background: #f3e5f5;
  border-color: #9c27b0;
}

.suggestion-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.priority-tag {
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 10px;
  color: white;
  font-weight: bold;
}

.priority-tag.high {
  background: #ff9800;
}

.priority-tag.medium {
  background: #2196f3;
}

.priority-tag.low {
  background: #9c27b0;
}

.suggestion-title {
  font-weight: bold;
  color: #333;
  font-size: 14px;
}

.suggestion-detail {
  margin: 0;
  color: #666;
  font-size: 13px;
  line-height: 1.5;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.info-item {
  text-align: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.info-label {
  display: block;
  color: #999;
  font-size: 12px;
  margin-bottom: 4px;
}

.info-value {
  color: #333;
  font-weight: bold;
  font-size: 14px;
}

.skills-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skill-category h4 {
  margin: 0 0 8px;
  color: #667eea;
  font-size: 14px;
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.skill-tag {
  background: #e3f2fd;
  color: #1976d2;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.error-message {
  background: #ffebee;
  color: #c62828;
  padding: 16px;
  border-radius: 8px;
  margin-top: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.error-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #c62828;
  line-height: 1;
}

@media (max-width: 900px) {
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .header {
    flex-direction: column;
    gap: 16px;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
