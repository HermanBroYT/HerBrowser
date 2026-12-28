(() => {
  const offline = document.getElementById('offline');
  const content = document.getElementById('content');
  const loading = document.getElementById('loading');
  const refresh = document.getElementById('refresh');
  function showOffline(){ if(loading) loading.hidden=true; if(content) content.hidden=true; if(offline) offline.classList.add('show'); }
  function showContent(){ if(loading) loading.hidden=true; if(offline) offline.classList.remove('show'); if(content){content.hidden=false;content.classList.add('fade');} }
  async function check(){
    if(loading) loading.hidden=false;
    if(offline) offline.classList.remove('show');
    if(content) content.hidden=true;
    // navigator.onLine is combined with a short same-origin request when hosted online.
    if(!navigator.onLine){showOffline();return;}
    try {
      await new Promise((resolve,reject)=>{const probe=new Image();const timer=setTimeout(()=>reject(new Error('timeout')),4000);probe.onload=()=>{clearTimeout(timer);resolve();};probe.onerror=()=>{clearTimeout(timer);reject(new Error('offline'));};probe.src='https://www.google.com/favicon.ico?herbrowser='+Date.now();});
      showContent();
    } catch(e) { showOffline(); }
  }
  if(refresh) refresh.addEventListener('click',check);
  window.HerPage={check,showOffline,showContent};
  window.addEventListener('online',check); window.addEventListener('offline',showOffline);
  check();
})();
