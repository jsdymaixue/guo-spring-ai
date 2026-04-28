<template>
  <div class="exam-generator">
    <div class="generator-header">
      <h2>📝 小学生试卷生成器</h2>
      <p>根据教材版本和年级要求生成标准化试卷</p>
    </div>

    <div class="generator-form">
      <div class="form-row">
        <div class="form-group">
          <label for="subject">学科选择</label>
          <select id="subject" v-model="form.subject" class="form-control" @change="loadTextbooks">
            <option value="">请选择学科</option>
            <option v-for="(name, key) in subjects" :key="key" :value="key">
              {{ name }}
            </option>
          </select>
        </div>

        <div class="form-group">
          <label for="textbook">教材版本</label>
          <select id="textbook" v-model="form.textbookVersion" class="form-control">
            <option value="">请选择教材版本</option>
            <option v-for="(name, key) in currentTextbooks" :key="key" :value="name">
              {{ name }}
            </option>
          </select>
        </div>

        <div class="form-group">
          <label for="grade">年级选择</label>
          <select id="grade" v-model="form.grade" class="form-control">
            <option value="">请选择年级</option>
            <option v-for="g in grades" :key="g" :value="g">
              {{ g }}年级
            </option>
          </select>
        </div>
      </div>

      <div class="form-row">
        <div class="form-group">
          <label for="difficulty">难度等级</label>
          <select id="difficulty" v-model="form.difficulty" class="form-control">
            <option value="">请选择难度</option>
            <option v-for="(name, key) in difficulties" :key="key" :value="key">
              {{ name }}
            </option>
          </select>
        </div>

        <div class="form-group">
          <label for="questionCount">题目数量: {{ form.questionCount }} 道</label>
          <input 
            type="range" 
            id="questionCount" 
            v-model.number="form.questionCount" 
            min="5" 
            max="50" 
            step="1"
            class="form-range"
          />
          <div class="range-labels">
            <span>5</span>
            <span>25</span>
            <span>50</span>
          </div>
        </div>

        <div class="form-group">
          <label for="duration">考试时长: {{ form.duration }} 分钟</label>
          <input 
            type="range" 
            id="duration" 
            v-model.number="form.duration" 
            min="10" 
            max="120" 
            step="10"
            class="form-range"
          />
          <div class="range-labels">
            <span>10</span>
            <span>60</span>
            <span>120</span>
          </div>
        </div>
      </div>

      <button 
        class="generate-btn" 
        @click="generateExam" 
        :disabled="!isFormValid || isLoading"
      >
        {{ isLoading ? '正在生成试卷...' : '生成试卷' }}
      </button>
    </div>

    <div v-if="examPaper" class="exam-preview">
      <div class="preview-header">
        <h3>📋 试卷预览</h3>
        <div class="preview-actions">
          <button class="action-btn" @click="exportExam">导出试卷</button>
          <button class="action-btn secondary" @click="clearExam">重新生成</button>
        </div>
      </div>

      <div class="exam-content">
        <div class="exam-title">
          <h2>{{ examPaper.title }}</h2>
          <div class="exam-info">
            <span>考试时长：{{ examPaper.duration }}分钟</span>
            <span>满分：{{ examPaper.totalScore }}分</span>
            <span>学科：{{ getSubjectName(examPaper.subject) }}</span>
            <span>年级：{{ examPaper.grade }}年级</span>
            <span>难度：{{ getDifficultyName(examPaper.difficulty) }}</span>
          </div>
        </div>

        <div class="questions-section">
          <div v-if="choiceQuestions.length > 0">
            <h4>一、选择题（每题2分，共{{ choiceQuestions.length * 2 }}分）</h4>
            <div v-for="(q, index) in choiceQuestions" :key="q.id" class="question-item">
              <div class="question-number">{{ index + 1 }}.</div>
              <div class="question-content">
                <p>{{ q.content }}</p>
                <div class="options">
                  <span v-for="(opt, i) in q.options" :key="i" class="option">
                    {{ ['A', 'B', 'C', 'D'][i] }}. {{ opt }}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="fillBlankQuestions.length > 0">
            <h4>二、填空题（每题2分，共{{ fillBlankQuestions.length * 2 }}分）</h4>
            <div v-for="(q, index) in fillBlankQuestions" :key="q.id" class="question-item">
              <div class="question-number">{{ index + 1 }}.</div>
              <div class="question-content">
                <p>{{ q.content }} ________</p>
              </div>
            </div>
          </div>

          <div v-if="calculationQuestions.length > 0">
            <h4>三、计算题（每题5分，共{{ calculationQuestions.length * 5 }}分）</h4>
            <div v-for="(q, index) in calculationQuestions" :key="q.id" class="question-item">
              <div class="question-number">{{ index + 1 }}.</div>
              <div class="question-content">
                <p>{{ q.content }}</p>
                <div class="answer-area"></div>
              </div>
            </div>
          </div>

          <div v-if="applicationQuestions.length > 0">
            <h4>四、应用题（每题5分，共{{ applicationQuestions.length * 5 }}分）</h4>
            <div v-for="(q, index) in applicationQuestions" :key="q.id" class="question-item">
              <div class="question-number">{{ index + 1 }}.</div>
              <div class="question-content">
                <p>{{ q.content }}</p>
                <div class="answer-area"></div>
              </div>
            </div>
          </div>

          <div v-if="readingQuestions.length > 0">
            <h4>五、阅读理解（共{{ readingQuestions.length * 10 }}分）</h4>
            <div v-if="examPaper.readingPassage" class="reading-passage">
              <h5>阅读短文</h5>
              <p>{{ examPaper.readingPassage }}</p>
            </div>
            <div class="reading-questions">
              <h5>根据短文回答问题</h5>
              <div v-for="(q, index) in readingQuestions" :key="q.id" class="question-item">
                <div class="question-number">{{ index + 1 }}.</div>
                <div class="question-content">
                  <p>{{ q.content }}</p>
                  <div class="answer-area"></div>
                </div>
              </div>
            </div>
          </div>

          <div v-if="writingQuestions.length > 0">
            <h4>六、写作表达（共{{ writingQuestions.length * 20 }}分）</h4>
            <div v-for="(q, index) in writingQuestions" :key="q.id" class="question-item">
              <div class="question-number">{{ index + 1 }}.</div>
              <div class="question-content">
                <p>{{ q.content }}</p>
                <div class="writing-area"></div>
              </div>
            </div>
          </div>

          <div v-if="shortAnswerQuestions.length > 0">
            <h4>七、简答题（每题5分，共{{ shortAnswerQuestions.length * 5 }}分）</h4>
            <div v-for="(q, index) in shortAnswerQuestions" :key="q.id" class="question-item">
              <div class="question-number">{{ index + 1 }}.</div>
              <div class="question-content">
                <p>{{ q.content }}</p>
                <div class="answer-area"></div>
              </div>
            </div>
          </div>
        </div>

        <div class="answers-section" v-if="showAnswers">
          <h4>📝 参考答案与评分标准</h4>
          <div v-for="q in examPaper.questions" :key="q.id" class="answer-item">
            <p class="question-text">{{ q.content.substring(0, 50) }}...</p>
            <p class="answer-text">答案：{{ q.answer || '略' }}</p>
            <p class="analysis-text">解析：{{ q.analysis || '详见评分标准' }}</p>
          </div>
        </div>

        <button class="toggle-answers" @click="showAnswers = !showAnswers">
          {{ showAnswers ? '隐藏答案' : '查看答案' }}
        </button>
      </div>
    </div>

    <div v-if="error" class="error-message">
      {{ error }}
      <button @click="error = null">×</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ExamGenerator',
  data() {
    return {
      form: {
        subject: '',
        textbookVersion: '',
        grade: '',
        difficulty: '',
        questionCount: 10,
        duration: 30
      },
      subjects: {},
      grades: [],
      difficulties: {},
      textbooks: {},
      examPaper: null,
      isLoading: false,
      showAnswers: false,
      error: null
    };
  },
  computed: {
    isFormValid() {
      return this.form.subject && this.form.grade && this.form.difficulty;
    },
    currentTextbooks() {
      return this.textbooks[this.form.subject] || {};
    },
    choiceQuestions() {
      return this.examPaper?.questions?.filter(q => q.type === '选择题') || [];
    },
    fillBlankQuestions() {
      return this.examPaper?.questions?.filter(q => q.type === '填空题') || [];
    },
    calculationQuestions() {
      return this.examPaper?.questions?.filter(q => q.type === '计算题') || [];
    },
    applicationQuestions() {
      return this.examPaper?.questions?.filter(q => q.type === '应用题') || [];
    },
    readingQuestions() {
      return this.examPaper?.questions?.filter(q => q.type === '阅读理解') || [];
    },
    writingQuestions() {
      return this.examPaper?.questions?.filter(q => q.type === '写作题') || [];
    },
    shortAnswerQuestions() {
      return this.examPaper?.questions?.filter(q => q.type === '解答题') || [];
    }
  },
  mounted() {
    this.loadOptions();
  },
  methods: {
    async loadOptions() {
      try {
        const [subjectsRes, gradesRes, difficultiesRes, textbooksRes] = await Promise.all([
          fetch('http://localhost:8080/api/exam/subjects'),
          fetch('http://localhost:8080/api/exam/grades'),
          fetch('http://localhost:8080/api/exam/difficulties'),
          fetch('http://localhost:8080/api/exam/textbooks')
        ]);
        
        const subjects = await subjectsRes.json();
        const grades = await gradesRes.json();
        const difficulties = await difficultiesRes.json();
        const textbooks = await textbooksRes.json();
        
        this.subjects = subjects.data;
        this.grades = grades.data;
        this.difficulties = difficulties.data;
        this.textbooks = textbooks.data;
      } catch (e) {
        console.error('加载选项失败:', e);
      }
    },
    loadTextbooks() {
      this.form.textbookVersion = '';
    },
    async generateExam() {
      if (!this.isFormValid) return;
      
      this.isLoading = true;
      this.error = null;
      this.examPaper = null;
      
      try {
        const requestData = {
          subject: this.form.subject,
          grade: this.form.grade,
          difficulty: this.form.difficulty,
          questionCount: this.form.questionCount,
          duration: this.form.duration,
          textbookVersion: this.form.textbookVersion
        };
        
        const response = await fetch('http://localhost:8080/api/exam/generate', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(requestData)
        });
        
        const result = await response.json();
        
        if (result.status === 'success') {
          this.examPaper = result.data;
        } else {
          this.error = result.message || '生成失败';
        }
      } catch (e) {
        this.error = '请求失败: ' + e.message;
      } finally {
        this.isLoading = false;
      }
    },
    exportExam() {
      if (!this.examPaper) return;
      
      let htmlContent = `
<!DOCTYPE html>
<html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word'>
<head>
<meta charset="UTF-8">
<title>${this.examPaper.title}</title>
<style>
  body { font-family: 'SimSun', 'Microsoft YaHei', sans-serif; font-size: 16px; line-height: 1.8; }
  .title { text-align: center; font-size: 24px; font-weight: bold; margin-bottom: 20px; }
  .info { text-align: center; margin-bottom: 30px; color: #666; }
  .info span { margin: 0 15px; }
  .section { margin-bottom: 30px; }
  .section-title { font-size: 18px; font-weight: bold; margin-bottom: 15px; padding-bottom: 5px; border-bottom: 2px solid #667eea; }
  .question { margin-bottom: 15px; }
  .question-number { font-weight: bold; color: #667eea; }
  .question-content { margin-left: 20px; }
  .options { margin-left: 30px; }
  .option { margin-bottom: 5px; }
  .answer-area { border: 1px dashed #ccc; padding: 10px; margin-top: 10px; min-height: 80px; }
  .writing-area { border: 1px dashed #ccc; padding: 10px; margin-top: 10px; min-height: 200px; }
  .page-break { page-break-after: always; }
</style>
</head>
<body>
  <div class="title">${this.examPaper.title}</div>
  <div class="info">
    <span>考试时长：${this.examPaper.duration}分钟</span>
    <span>满分：${this.examPaper.totalScore}分</span>
    <span>学科：${this.getSubjectName(this.examPaper.subject)}</span>
    <span>年级：${this.examPaper.grade}年级</span>
  </div>
`;

      let sectionIndex = 1;
      
      if (this.choiceQuestions.length > 0) {
        htmlContent += `<div class="section">
  <div class="section-title">${sectionIndex}、选择题（每题2分，共${this.choiceQuestions.length * 2}分）</div>`;
        this.choiceQuestions.forEach((q, i) => {
          htmlContent += `<div class="question">
    <span class="question-number">${i + 1}.</span>
    <span class="question-content">${q.content}</span>
    <div class="options">`;
          q.options.forEach((opt, j) => {
            htmlContent += `<div class="option">${['A', 'B', 'C', 'D'][j]}. ${opt}</div>`;
          });
          htmlContent += `</div></div>`;
        });
        htmlContent += '</div>';
        sectionIndex++;
      }
      
      if (this.fillBlankQuestions.length > 0) {
        htmlContent += `<div class="section">
  <div class="section-title">${sectionIndex}、填空题（每题2分，共${this.fillBlankQuestions.length * 2}分）</div>`;
        this.fillBlankQuestions.forEach((q, i) => {
          htmlContent += `<div class="question">
    <span class="question-number">${i + 1}.</span>
    <span class="question-content">${q.content} ________________________</span>
  </div>`;
        });
        htmlContent += '</div>';
        sectionIndex++;
      }
      
      if (this.calculationQuestions.length > 0) {
        htmlContent += `<div class="section">
  <div class="section-title">${sectionIndex}、计算题（每题5分，共${this.calculationQuestions.length * 5}分）</div>`;
        this.calculationQuestions.forEach((q, i) => {
          htmlContent += `<div class="question">
    <span class="question-number">${i + 1}.</span>
    <span class="question-content">${q.content}</span>
    <div class="answer-area"></div>
  </div>`;
        });
        htmlContent += '</div>';
        sectionIndex++;
      }
      
      if (this.applicationQuestions.length > 0) {
        htmlContent += `<div class="section">
  <div class="section-title">${sectionIndex}、应用题（每题5分，共${this.applicationQuestions.length * 5}分）</div>`;
        this.applicationQuestions.forEach((q, i) => {
          htmlContent += `<div class="question">
    <span class="question-number">${i + 1}.</span>
    <span class="question-content">${q.content}</span>
    <div class="answer-area"></div>
  </div>`;
        });
        htmlContent += '</div>';
        sectionIndex++;
      }
      
      if (this.readingQuestions.length > 0) {
        htmlContent += `<div class="section">
  <div class="section-title">${sectionIndex}、阅读理解（共${this.readingQuestions.length * 10}分）</div>`;
        this.readingQuestions.forEach((q, i) => {
          htmlContent += `<div class="question">
    <span class="question-number">${i + 1}.</span>
    <span class="question-content">${q.content}</span>
    <div class="answer-area"></div>
  </div>`;
        });
        htmlContent += '</div>';
        sectionIndex++;
      }
      
      if (this.writingQuestions.length > 0) {
        htmlContent += `<div class="section">
  <div class="section-title">${sectionIndex}、写作表达（共${this.writingQuestions.length * 20}分）</div>`;
        this.writingQuestions.forEach((q, i) => {
          htmlContent += `<div class="question">
    <span class="question-number">${i + 1}.</span>
    <span class="question-content">${q.content}</span>
    <div class="writing-area"></div>
  </div>`;
        });
        htmlContent += '</div>';
        sectionIndex++;
      }
      
      if (this.shortAnswerQuestions.length > 0) {
        htmlContent += `<div class="section">
  <div class="section-title">${sectionIndex}、简答题（每题5分，共${this.shortAnswerQuestions.length * 5}分）</div>`;
        this.shortAnswerQuestions.forEach((q, i) => {
          htmlContent += `<div class="question">
    <span class="question-number">${i + 1}.</span>
    <span class="question-content">${q.content}</span>
    <div class="answer-area"></div>
  </div>`;
        });
        htmlContent += '</div>';
      }
      
      htmlContent += '</body></html>';
      
      const blob = new Blob(['\uFEFF' + htmlContent], { type: 'application/msword;charset=utf-8' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = this.examPaper.title + '.doc';
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
    },
    clearExam() {
      this.examPaper = null;
      this.showAnswers = false;
    },
    getSubjectName(key) {
      return this.subjects[key] || key;
    },
    getDifficultyName(key) {
      return this.difficulties[key] || key;
    }
  }
};
</script>

<style scoped>
.exam-generator {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.generator-header {
  text-align: center;
  margin-bottom: 30px;
}

.generator-header h2 {
  font-size: 1.75rem;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 10px;
}

.generator-header p {
  color: var(--text-secondary);
  font-size: 1rem;
}

.generator-form {
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  padding: 28px;
  box-shadow: var(--shadow-lg);
  margin-bottom: 30px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group label {
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 10px;
  font-size: 0.9rem;
}

.form-control {
  padding: 14px 16px;
  border: 2px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: 1rem;
  transition: all var(--transition-fast);
  background: var(--card-bg);
}

.form-control:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-range {
  width: 100%;
  height: 8px;
  border-radius: 4px;
  background: var(--border-light);
  outline: none;
  cursor: pointer;
  appearance: none;
}

.form-range::-webkit-slider-thumb {
  appearance: none;
  width: 20px;
  height: 20px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  border-radius: 50%;
  cursor: pointer;
  box-shadow: var(--shadow-md);
}

.range-labels {
  display: flex;
  justify-content: space-between;
  font-size: 0.75rem;
  color: var(--text-muted);
  margin-top: 8px;
}

.generate-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  color: white;
  border: none;
  border-radius: var(--radius-md);
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-md);
}

.generate-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-xl);
}

.generate-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.exam-preview {
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  overflow: hidden;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 28px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-bottom: 1px solid var(--border-color);
}

.preview-header h3 {
  margin: 0;
  color: var(--text-primary);
  font-size: 1.1rem;
}

.action-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%);
  color: white;
  border: none;
  border-radius: var(--radius-sm);
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 600;
  margin-left: 12px;
  transition: all var(--transition-fast);
  box-shadow: var(--shadow-sm);
}

.action-btn:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

.action-btn.secondary {
  background: var(--card-bg);
  color: var(--text-primary);
  border: 2px solid var(--border-color);
}

.action-btn.secondary:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.exam-content {
  padding: 28px;
}

.exam-title {
  text-align: center;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 3px solid var(--primary-color);
  position: relative;
}

.exam-title::after {
  content: '';
  position: absolute;
  bottom: -3px;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: var(--secondary-color);
  border-radius: 3px;
}

.exam-title h2 {
  color: var(--text-primary);
  margin-bottom: 16px;
  font-size: 1.5rem;
}

.exam-info {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 12px;
}

.exam-info span {
  background: rgba(102, 126, 234, 0.1);
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 0.875rem;
  color: var(--primary-color);
  font-weight: 500;
}

.questions-section {
  margin-bottom: 32px;
}

.questions-section h4 {
  color: var(--text-primary);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid var(--border-light);
  font-size: 1.1rem;
  position: relative;
}

.questions-section h4::before {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 40px;
  height: 2px;
  background: var(--primary-color);
}

.question-item {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  padding: 20px;
  background: var(--border-light);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.question-item:hover {
  background: rgba(102, 126, 234, 0.05);
}

.question-number {
  font-weight: 700;
  color: var(--primary-color);
  min-width: 32px;
  text-align: center;
  font-size: 1.1rem;
}

.question-content p {
  margin: 0 0 12px 0;
  color: var(--text-primary);
  line-height: 1.7;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option {
  padding: 10px 14px;
  background: var(--card-bg);
  border-radius: var(--radius-sm);
  font-size: 0.9rem;
  color: var(--text-secondary);
  border: 1px solid var(--border-color);
}

.answer-area {
  height: 70px;
  border: 2px dashed var(--border-color);
  border-radius: var(--radius-sm);
  margin-top: 12px;
  background: rgba(102, 126, 234, 0.03);
}

.writing-area {
  height: 180px;
  border: 2px dashed var(--border-color);
  border-radius: var(--radius-md);
  margin-top: 12px;
  background: rgba(102, 126, 234, 0.03);
}

.reading-passage {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-left: 4px solid var(--primary-color);
  padding: 20px;
  border-radius: var(--radius-md);
  margin-bottom: 20px;
}

.reading-passage h5 {
  margin: 0 0 12px 0;
  color: var(--primary-color);
  font-size: 1rem;
  font-weight: 600;
}

.reading-passage p {
  margin: 0;
  line-height: 1.8;
  color: var(--text-primary);
  font-size: 0.95rem;
  text-indent: 2em;
}

.reading-questions {
  margin-top: 16px;
}

.reading-questions h5 {
  margin: 0 0 16px 0;
  color: var(--text-primary);
  font-size: 0.95rem;
  font-weight: 600;
}

.answers-section {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.05) 0%, rgba(239, 68, 68, 0.02) 100%);
  border-radius: var(--radius-md);
  padding: 24px;
  margin-bottom: 24px;
  border: 1px solid rgba(245, 158, 11, 0.2);
}

.answers-section h4 {
  margin: 0 0 20px 0;
  color: var(--warning-color);
  font-size: 1.1rem;
}

.answer-item {
  padding: 18px;
  background: var(--card-bg);
  border-radius: var(--radius-sm);
  margin-bottom: 16px;
  box-shadow: var(--shadow-sm);
}

.answer-item:last-child {
  margin-bottom: 0;
}

.question-text {
  margin: 0 0 10px 0;
  color: var(--text-secondary);
  font-style: italic;
  font-size: 0.9rem;
}

.answer-text {
  margin: 0 0 8px 0;
  color: var(--success-color);
  font-weight: 600;
}

.analysis-text {
  margin: 0;
  color: var(--text-muted);
  font-size: 0.875rem;
}

.toggle-answers {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, var(--warning-color) 0%, #d97706 100%);
  color: white;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: var(--shadow-sm);
}

.toggle-answers:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

.error-message {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.1) 0%, rgba(239, 68, 68, 0.05) 100%);
  color: var(--error-color);
  padding: 18px 20px;
  border-radius: var(--radius-md);
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.error-message button {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: var(--error-color);
  padding: 0 10px;
}

@media (max-width: 768px) {
  .exam-generator {
    padding: 16px;
  }
  
  .form-row {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .generator-form {
    padding: 20px;
  }
  
  .exam-info {
    flex-direction: column;
    align-items: center;
  }
  
  .question-item {
    flex-direction: column;
    padding: 16px;
  }
  
  .question-number {
    text-align: left;
  }
  
  .exam-content {
    padding: 20px;
  }
  
  .action-btn {
    padding: 8px 14px;
    font-size: 0.8rem;
    margin-left: 8px;
  }
}

@media (max-width: 480px) {
  .exam-generator {
    padding: 12px;
  }
  
  .form-range::-webkit-slider-thumb {
    width: 18px;
    height: 18px;
  }
  
  .preview-header {
    flex-direction: column;
    gap: 12px;
  }
  
  .action-btn {
    margin-left: 0;
    margin-right: 8px;
  }
}
</style>