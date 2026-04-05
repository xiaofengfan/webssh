// 公共JavaScript文件，包含所有页面共享的功能

// 当前日期时间更新
function updateCurrentDateTime() {
  const now = new Date();
  const options = { 
    year: 'numeric', 
    month: '2-digit', 
    day: '2-digit',
    hour: '2-digit', 
    minute: '2-digit', 
    second: '2-digit',
    hour12: false
  };
  const dateTimeElement = document.getElementById('current-date-time');
  if (dateTimeElement) {
    dateTimeElement.textContent = now.toLocaleString('zh-CN', options);
  }
}

// 初始化并每秒更新一次当前日期时间
function initDateTime() {
  updateCurrentDateTime();
  setInterval(updateCurrentDateTime, 1000);
}

// 生成随机数据
function generateRandomData(min, max, count) {
  const data = [];
  for (let i = 0; i < count; i++) {
    data.push(Math.floor(Math.random() * (max - min + 1)) + min);
  }
  return data;
}

// 生成时间标签
function generateTimeLabels(count, interval = 'hour') {
  const labels = [];
  const now = new Date();
  
  for (let i = count - 1; i >= 0; i--) {
    const time = new Date(now);
    
    if (interval === 'hour') {
      time.setHours(now.getHours() - i);
      labels.push(`${time.getHours()}:00`);
    } else if (interval === 'day') {
      time.setDate(now.getDate() - i);
      labels.push(`${time.getMonth() + 1}/${time.getDate()}`);
    } else if (interval === 'week') {
      time.setDate(now.getDate() - i * 7);
      labels.push(`W${(Math.floor(i / 4) + 1)`);
    } else if (interval === 'month') {
      time.setMonth(now.getMonth() - i);
      labels.push(`${time.getFullYear()}/${time.getMonth() + 1}`);
    }
  }
  
  return labels;
}

// 添加按钮点击效果
function addButtonEffects() {
  const buttons = document.querySelectorAll('button:not(.no-effect)');
  buttons.forEach(button => {
    button.addEventListener('click', function() {
      // 添加点击效果
      this.classList.add('transform', 'scale-95', 'opacity-80');
      setTimeout(() => {
        this.classList.remove('transform', 'scale-95', 'opacity-80');
      }, 150);
      
      // 如果是有链接的按钮，不执行默认跳转
      if (this.hasAttribute('data-href')) {
        event.preventDefault();
        const href = this.getAttribute('data-href');
        setTimeout(() => {
          window.location.href = href;
        }, 150);
      }
    });
  });
}

// 页面页面导航高亮当前页面
function highlightNavigation() {
  const currentPath = window.location.pathname;
  const navLinks = document.querySelectorAll('.nav-link');
  
  navLinks.forEach(link => {
    const href = link.getAttribute('href');
    if (currentPath.includes(href)) {
      link.classList.add('bg-blue-800');
    }
  });
}

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
  initDateTime();
  addButtonEffects();
  highlightNavigation();
});
