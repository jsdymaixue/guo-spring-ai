<template>
  <div class="ai-analysis">
    <h2>AI辅助分析系统</h2>
    <p class="subtitle">利用Spring AI框架进行数据分析和自然语言交互</p>

    <div class="analysis-section">
      <div class="analysis-type-tabs">
        <button 
          :class="['tab-button', { active: activeTab === 'basic' }]"
          @click="activeTab = 'basic'"
        >
          基础分析
        </button>
        <button 
          :class="['tab-button', { active: activeTab === 'context' }]"
          @click="activeTab = 'context'"
        >
          带上下文分析
        </button>
        <button 
          :class="['tab-button', { active: activeTab === 'search' }]"
          @click="activeTab = 'search'"
        >
          相似内容搜索
        </button>
      </div>

      <div v-if="activeTab === 'basic'" class="analysis-form">
        <div class="form-group">
          <label for="query">分析问题：</label>
          <textarea 
            id="query"
            v-model="basicQuery"
            placeholder="请输入您的分析问题，例如：分析销售数据趋势"
            class="text-area"
          ></textarea>
        </div>
        
        <div class="form-group">
          <label for="data">数据：</label>
          <textarea 
            id="data"
            v-model="basicData"
            placeholder="请输入JSON格式的数据，例如：{'sales': [100, 200, 300]}"
            class="text-area"
          ></textarea>
        </div>
        
        <button 
          @click="analyzeBasic" 
          :disabled="!basicQuery || isLoading"
          class="action-button"
        >
          {{ isLoading ? '分析中...' : '开始分析' }}
        </button>
      </div>

      <div v-if="activeTab === 'context'" class="analysis-form">
        <div class="form-group">
          <label for="contextQuery">分析问题：</label>
          <textarea 
            id="contextQuery"
            v-model="contextQuery"
            placeholder="请输入您的分析问题"
            class="text-area"
          ></textarea>
        </div>
        
        <div class="form-group">
          <label for="context">上下文信息：</label>
          <textarea 
            id="context"
            v-model="contextText"
            placeholder="请输入上下文信息，每行一条"
            class="text-area"
          ></textarea>
          <p class="hint">提示：每行输入一条上下文信息</p>
        </div>
        
        <button 
          @click="analyzeWithContext" 
          :disabled="!contextQuery || isLoading"
          class="action-button"
        >
          {{ isLoading ? '分析中...' : '开始分析' }}
        </button>
      </div>

      <div v-if="activeTab === 'search'" class="analysis-form">
        <div class="form-group">
          <label for="searchQuery">搜索查询：</label>
          <input 
            id="searchQuery"
            v-model="searchQuery"
            placeholder="请输入搜索查询"
            class="text-input"
          />
        </div>
        
        <button 
          @click="searchSimilar" 
          :disabled="!searchQuery || isLoading"
          class="action-button"
        >
          {{ isLoading ? '搜索中...' : '开始搜索' }}
        </button>
      </div>
    </div>

    <div v-if="analysisResult" class="result-section">
      <h3>分析结果</h3>
      <div class="result-content">
        <pre>{{ analysisResult }}</pre>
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
  name: 'AiAnalysis',
  data() {
    return {
      activeTab: 'basic',
      basicQuery: '',
      basicData: '',
      contextQuery: '',
      contextText: '',
      searchQuery: '',
      analysisResult: null,
      isLoading: false,
      error: null
    };
  },
  methods: {
    async analyzeBasic() {
      if (!this.basicQuery) {
        this.error = '请输入分析问题';
        return;
      }

      this.isLoading = true;
      this.error = null;
      this.analysisResult = null;

      try {
        let data = {};
        if (this.basicData) {
          try {
            data = JSON.parse(this.basicData);
          } catch (e) {
            this.error = '数据格式错误，请输入有效的JSON';
            this.isLoading = false;
            return;
          }
        }

        const response = await fetch('http://localhost:8080/api/analysis/analyze', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            query: this.basicQuery,
            data: data
          })
        });

        const result = await response.json();

        if (result.status === 'success') {
          this.analysisResult = result.data;
        } else {
          this.error = result.message || '分析失败';
        }
      } catch (err) {
        this.error = '分析失败：' + err.message;
      } finally {
        this.isLoading = false;
      }
    },

    async analyzeWithContext() {
      if (!this.contextQuery) {
        this.error = '请输入分析问题';
        return;
      }

      this.isLoading = true;
      this.error = null;
      this.analysisResult = null;

      try {
        const context = this.contextText
          .split('\n')
          .map(line => line.trim())
          .filter(line => line.length > 0);

        const response = await fetch('http://localhost:8080/api/analysis/analyze-with-context', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            query: this.contextQuery,
            context: context
          })
        });

        const result = await response.json();

        if (result.status === 'success') {
          this.analysisResult = result.data;
        } else {
          this.error = result.message || '分析失败';
        }
      } catch (err) {
        this.error = '分析失败：' + err.message;
      } finally {
        this.isLoading = false;
      }
    },

    async searchSimilar() {
      if (!this.searchQuery) {
        this.error = '请输入搜索查询';
        return;
      }

      this.isLoading = true;
      this.error = null;
      this.analysisResult = null;

      try {
        const response = await fetch('http://localhost:8080/api/analysis/search', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            query: this.searchQuery
          })
        });

        const result = await response.json();

        if (result.status === 'success') {
          this.analysisResult = JSON.stringify(result.data, null, 2);
        } else {
          this.error = result.message || '搜索失败';
        }
      } catch (err) {
        this.error = '搜索失败：' + err.message;
      } finally {
        this.isLoading = false;
      }
    }
  }
};
</script>

<style scoped>
.ai-analysis {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

h2 {
  color: #3498db;
  margin-bottom: 0.5rem;
  text-align: center;
}

.subtitle {
  text-align: center;
  color: #666;
  margin-bottom: 2rem;
}

.analysis-section {
  margin-bottom: 2rem;
}

.analysis-type-tabs {
  display: flex;
  margin-bottom: 1.5rem;
  border-bottom: 1px solid #eee;
}

.tab-button {
  padding: 0.75rem 1.5rem;
  background: none;
  border: none;
  border-bottom: 2px solid transparent;
  cursor: pointer;
  font-size: 1rem;
  color: #666;
  transition: all 0.3s ease;
}

.tab-button:hover {
  color: #3498db;
}

.tab-button.active {
  color: #3498db;
  border-bottom-color: #3498db;
}

.analysis-form {
  background-color: #f8f9fa;
  padding: 1.5rem;
  border-radius: 8px;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: bold;
  color: #333;
}

.text-area {
  width: 100%;
  padding: 1rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  resize: vertical;
  min-height: 100px;
  font-size: 1rem;
  font-family: monospace;
}

.text-input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.hint {
  font-size: 0.8rem;
  color: #666;
  margin-top: 0.25rem;
}

.action-button {
  background-color: #3498db;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
  transition: background-color 0.3s;
  width: 100%;
}

.action-button:hover {
  background-color: #2980b9;
}

.action-button:disabled {
  background-color: #bdc3c7;
  cursor: not-allowed;
}

.result-section {
  margin-top: 2rem;
  padding-top: 2rem;
  border-top: 1px solid #eee;
}

.result-section h3 {
  color: #3498db;
  margin-bottom: 1rem;
}

.result-content {
  background-color: #f8f9fa;
  padding: 1.5rem;
  border-radius: 8px;
  max-height: 400px;
  overflow-y: auto;
}

.result-content pre {
  margin: 0;
  white-space: pre-wrap;
  font-family: monospace;
  line-height: 1.5;
}

.error-message {
  background-color: #ffebee;
  color: #c62828;
  padding: 1rem;
  border-radius: 4px;
  margin-top: 1rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.error-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #c62828;
}

@media (max-width: 768px) {
  .ai-analysis {
    padding: 1rem;
  }
  
  .analysis-type-tabs {
    flex-direction: column;
  }
  
  .tab-button {
    border-bottom: none;
    border-left: 2px solid transparent;
    text-align: left;
  }
  
  .tab-button.active {
    border-left-color: #3498db;
    border-bottom-color: transparent;
  }
}
</style>
