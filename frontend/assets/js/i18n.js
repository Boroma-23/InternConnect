/* InternConnect Multilingual Dictionary (en, es, hi, pt, zh, fr)
 * Note: Core UI strings are translated across all 6 languages; dynamic DB content stays in its authored language.
 */
window.IC_I18N = (function () {
  const dict = {
    en: {
      'nav.internships': 'Internships',
      'nav.jobs': 'Jobs',
      'nav.publicSpace': 'Public Space',
      'nav.resumeBuilder': 'Resume Builder',
      'nav.plans': 'Plans',
      'nav.login': 'Login',
      'nav.register': 'Register',
      'nav.dashboard': 'Dashboard',
      'nav.security': 'Security',
      'nav.admin': 'Admin',
      'nav.notifications': 'Notifications',
      'nav.logout': 'Logout',
      'hero.title': 'Launch your career with verified internships & fresher jobs',
      'hero.subtitle': 'Discover work-from-home, hybrid, and on-site opportunities directly from hiring teams.',
      'search.internships': 'Internships',
      'search.jobs': 'Fresher Jobs',
      'search.keywordPlaceholder': 'Search role, company, or skill (e.g. React, Java)',
      'search.locationPlaceholder': 'City or Remote',
      'search.button': 'Search',
      'section.categories': 'Popular categories',
      'section.featured': 'Featured internships',
      'section.recent': 'Recently posted',
      'section.remote': 'Work from home',
      'section.partTime': 'Part-time opportunities',
      'section.companies': 'Companies hiring now',
      'section.resources': 'Career resources',
      'action.viewAll': 'View all',
      'action.viewDetails': 'View details',
      'action.applyNow': 'Apply now',
      'action.save': 'Save',
      'action.saved': 'Saved',
      'action.submit': 'Submit',
      'action.cancel': 'Cancel',
      'action.verifyOtp': 'Verify OTP',
      'auth.loginTitle': 'Sign in to InternConnect',
      'auth.registerTitle': 'Create your InternConnect account',
      'auth.email': 'Email address',
      'auth.password': 'Password',
      'auth.forgot': 'Forgot password?',
      'msg.loading': 'Loading...',
      'msg.noResults': 'No matching opportunities found.',
      'msg.apiOffline': 'Backend API is not currently reachable. Start the Spring Boot server on port 8080 to sign in, search live listings, submit applications, and process payments.',
      'msg.frenchOtpTitle': 'Verify email to switch to French',
      'msg.frenchOtpDesc': 'Switching language preference to French requires email OTP verification for security.',
      'msg.requiredField': 'This field is required.',
      'msg.invalidEmail': 'Please enter a valid email address.',
      'plans.heading': 'Subscription Plans & Billing', 'plans.description': 'Monthly application quotas are enforced server-side. Payments are processed securely through Razorpay.', 'plans.history': 'Payment & Invoice History', 'plans.signInHistory': 'Sign in to view your payment history and invoices.', 'plans.unlimited': 'Unlimited applications / month', 'plans.application': 'application', 'plans.applications': 'applications', 'plans.fullMarketplace': 'Full marketplace & filters', 'plans.tracking': 'Real-time application tracking', 'plans.current': 'Current', 'plans.popular': 'Popular', 'plans.active': 'Active Plan', 'plans.included': 'Included by default', 'plans.upgrade': 'Upgrade to', 'plans.noPayments': 'No payment records yet.', 'plans.date': 'Date', 'plans.purpose': 'Purpose', 'plans.amount': 'Amount', 'plans.status': 'Status', 'plans.order': 'Razorpay Order', 'plans.reference': 'Reference'
    },
    es: {
      'nav.internships': 'Pasantías',
      'nav.jobs': 'Empleos',
      'nav.publicSpace': 'Espacio Público',
      'nav.resumeBuilder': 'Crear CV',
      'nav.plans': 'Planes',
      'nav.login': 'Iniciar sesión',
      'nav.register': 'Registrarse',
      'nav.dashboard': 'Panel',
      'nav.security': 'Seguridad',
      'nav.admin': 'Admin',
      'nav.notifications': 'Notificaciones',
      'nav.logout': 'Cerrar sesión',
      'hero.title': 'Impulsa tu carrera con pasantías verificadas y primeros empleos',
      'hero.subtitle': 'Descubre oportunidades remotas, híbridas y presenciales directamente de equipos de selección.',
      'search.internships': 'Pasantías',
      'search.jobs': 'Primeros empleos',
      'search.keywordPlaceholder': 'Buscar puesto, empresa o habilidad',
      'search.locationPlaceholder': 'Ciudad o Remoto',
      'search.button': 'Buscar',
      'section.categories': 'Categorías populares',
      'section.featured': 'Pasantías destacadas',
      'section.recent': 'Publicadas recientemente',
      'section.remote': 'Trabajo remoto',
      'section.partTime': 'Medio tiempo',
      'section.companies': 'Empresas contratando',
      'section.resources': 'Recursos profesionales',
      'action.viewAll': 'Ver todo',
      'action.viewDetails': 'Ver detalles',
      'action.applyNow': 'Postularme',
      'action.save': 'Guardar',
      'action.saved': 'Guardado',
      'action.submit': 'Enviar',
      'action.cancel': 'Cancelar',
      'action.verifyOtp': 'Verificar OTP',
      'auth.loginTitle': 'Inicia sesión en InternConnect',
      'auth.registerTitle': 'Crea tu cuenta en InternConnect',
      'auth.email': 'Correo electrónico',
      'auth.password': 'Contraseña',
      'auth.forgot': '¿Olvidaste tu contraseña?',
      'msg.loading': 'Cargando...',
      'msg.noResults': 'No se encontraron oportunidades.',
      'msg.apiOffline': 'El servidor API no está disponible. Inicia Spring Boot en el puerto 8080 para funciones en vivo.',
      'msg.frenchOtpTitle': 'Verifica tu correo para cambiar a francés',
      'msg.frenchOtpDesc': 'Cambiar al idioma francés requiere verificación OTP por correo electrónico.',
      'msg.requiredField': 'Este campo es obligatorio.',
      'msg.invalidEmail': 'Ingresa un correo electrónico válido.',
      'plans.heading': 'Planes y facturación', 'plans.description': 'Los límites mensuales de solicitudes se aplican en el servidor. Los pagos se procesan de forma segura mediante Razorpay.', 'plans.history': 'Historial de pagos y facturas', 'plans.signInHistory': 'Inicia sesión para ver tu historial de pagos y facturas.', 'plans.unlimited': 'Solicitudes ilimitadas / mes', 'plans.application': 'solicitud', 'plans.applications': 'solicitudes', 'plans.fullMarketplace': 'Mercado completo y filtros', 'plans.tracking': 'Seguimiento de solicitudes en tiempo real', 'plans.current': 'Actual', 'plans.popular': 'Popular', 'plans.active': 'Plan activo', 'plans.included': 'Incluido por defecto', 'plans.upgrade': 'Mejorar a', 'plans.noPayments': 'Aún no hay pagos.', 'plans.date': 'Fecha', 'plans.purpose': 'Concepto', 'plans.amount': 'Importe', 'plans.status': 'Estado', 'plans.order': 'Pedido de Razorpay', 'plans.reference': 'Referencia'
    },
    hi: {
      'nav.internships': 'इंटर्नशिप',
      'nav.jobs': 'नौकरियाँ',
      'nav.publicSpace': 'पब्लिक स्पेस',
      'nav.resumeBuilder': 'रिज़्यूमे बिल्डर',
      'nav.plans': 'प्लान्स',
      'nav.login': 'लॉगिन',
      'nav.register': 'रजिस्टर',
      'nav.dashboard': 'डैशबोर्ड',
      'nav.security': 'सुरक्षा',
      'nav.admin': 'एडमिन',
      'nav.notifications': 'सूचनाएँ',
      'nav.logout': 'लॉगआउट',
      'hero.title': 'सत्यापित इंटर्नशिप और फ्रेशर नौकरियों के साथ करियर शुरू करें',
      'hero.subtitle': 'सीधे हायरिंग टीमों से वर्क-फ्रॉम-होम, हाइब्रिड और ऑन-साइट अवसर खोजें।',
      'search.internships': 'इंटर्नशिप',
      'search.jobs': 'फ्रेशर जॉब्स',
      'search.keywordPlaceholder': 'रोल, कंपनी या स्किल खोजें (जैसे React, Java)',
      'search.locationPlaceholder': 'शहर या रिमोट',
      'search.button': 'खोजें',
      'section.categories': 'लोकप्रिय श्रेणियाँ',
      'section.featured': 'चुनिंदा इंटर्नशिप',
      'section.recent': 'हाल ही में पोस्ट की गईं',
      'section.remote': 'वर्क फ्रॉम होम',
      'section.partTime': 'पार्ट-टाइम अवसर',
      'section.companies': 'हायरिंग कंपनियाँ',
      'section.resources': 'करियर संसाधन',
      'action.viewAll': 'सभी देखें',
      'action.viewDetails': 'विवरण देखें',
      'action.applyNow': 'आवेदन करें',
      'action.save': 'सेव करें',
      'action.saved': 'सेव किया गया',
      'action.submit': 'जमा करें',
      'action.cancel': 'रद्द करें',
      'action.verifyOtp': 'OTP सत्यापित करें',
      'auth.loginTitle': 'InternConnect में साइन इन करें',
      'auth.registerTitle': 'अपना InternConnect खाता बनाएँ',
      'auth.email': 'ईमेल पता',
      'auth.password': 'पासवर्ड',
      'auth.forgot': 'पासवर्ड भूल गए?',
      'msg.loading': 'लोड हो रहा है...',
      'msg.noResults': 'कोई मिलते-जुलते अवसर नहीं मिले।',
      'msg.apiOffline': 'बैकएंड API उपलब्ध नहीं है। लाइव डेटा और लॉगिन के लिए पोर्ट 8080 पर Spring Boot सर्वर शुरू करें।',
      'msg.frenchOtpTitle': 'फ़्रेंच में बदलने के लिए ईमेल सत्यापित करें',
      'msg.frenchOtpDesc': 'सुरक्षा के लिए फ़्रेंच भाषा चुनने पर ईमेल OTP सत्यापन आवश्यक है।',
      'msg.requiredField': 'यह फ़ील्ड आवश्यक है।',
      'msg.invalidEmail': 'कृपया मान्य ईमेल पता दर्ज करें।',
      'plans.heading': 'सब्सक्रिप्शन प्लान और बिलिंग', 'plans.description': 'मासिक आवेदन सीमा सर्वर पर लागू होती है। भुगतान Razorpay के माध्यम से सुरक्षित रूप से किए जाते हैं।', 'plans.history': 'भुगतान और इनवॉइस इतिहास', 'plans.signInHistory': 'भुगतान इतिहास और इनवॉइस देखने के लिए लॉगिन करें।', 'plans.unlimited': 'प्रति माह असीमित आवेदन', 'plans.application': 'आवेदन', 'plans.applications': 'आवेदन', 'plans.fullMarketplace': 'पूरा मार्केटप्लेस और फ़िल्टर', 'plans.tracking': 'रीयल-टाइम आवेदन ट्रैकिंग', 'plans.current': 'वर्तमान', 'plans.popular': 'लोकप्रिय', 'plans.active': 'सक्रिय प्लान', 'plans.included': 'डिफ़ॉल्ट रूप से शामिल', 'plans.upgrade': 'इसमें अपग्रेड करें', 'plans.noPayments': 'अभी कोई भुगतान रिकॉर्ड नहीं है।', 'plans.date': 'तारीख', 'plans.purpose': 'उद्देश्य', 'plans.amount': 'राशि', 'plans.status': 'स्थिति', 'plans.order': 'Razorpay ऑर्डर', 'plans.reference': 'संदर्भ'
    },
    pt: {
      'nav.internships': 'Estágios',
      'nav.jobs': 'Vagas',
      'nav.publicSpace': 'Espaço Público',
      'nav.resumeBuilder': 'Currículo',
      'nav.plans': 'Planos',
      'nav.login': 'Entrar',
      'nav.register': 'Cadastrar',
      'nav.dashboard': 'Painel',
      'nav.security': 'Segurança',
      'nav.admin': 'Admin',
      'nav.notifications': 'Notificações',
      'nav.logout': 'Sair',
      'hero.title': 'Inicie sua carreira com estágios verificados e vagas júnior',
      'hero.subtitle': 'Descubra oportunidades remotas, híbridas e presenciais diretamente com recrutadores.',
      'search.internships': 'Estágios',
      'search.jobs': 'Vagas Júnior',
      'search.keywordPlaceholder': 'Buscar cargo, empresa ou habilidade',
      'search.locationPlaceholder': 'Cidade ou Remoto',
      'search.button': 'Buscar',
      'section.categories': 'Categorias populares',
      'section.featured': 'Estágios em destaque',
      'section.recent': 'Publicados recentemente',
      'section.remote': 'Trabalho remoto',
      'section.partTime': 'Meio período',
      'section.companies': 'Empresas contratando',
      'section.resources': 'Recursos de carreira',
      'action.viewAll': 'Ver tudo',
      'action.viewDetails': 'Ver detalhes',
      'action.applyNow': 'Candidatar-se',
      'action.save': 'Salvar',
      'action.saved': 'Salvo',
      'action.submit': 'Enviar',
      'action.cancel': 'Cancelar',
      'action.verifyOtp': 'Verificar OTP',
      'auth.loginTitle': 'Entrar no InternConnect',
      'auth.registerTitle': 'Crie sua conta no InternConnect',
      'auth.email': 'E-mail',
      'auth.password': 'Senha',
      'auth.forgot': 'Esqueceu a senha?',
      'msg.loading': 'Carregando...',
      'msg.noResults': 'Nenhuma oportunidade encontrada.',
      'msg.apiOffline': 'A API não está acessível. Inicie o servidor Spring Boot na porta 8080.',
      'msg.frenchOtpTitle': 'Verifique seu e-mail para mudar para francês',
      'msg.frenchOtpDesc': 'Mudar para francês exige verificação OTP por e-mail.',
      'msg.requiredField': 'Este campo é obrigatório.',
      'msg.invalidEmail': 'Digite um e-mail válido.',
      'plans.heading': 'Planos e cobrança', 'plans.description': 'Os limites mensais de candidaturas são aplicados no servidor. Os pagamentos são processados com segurança pelo Razorpay.', 'plans.history': 'Histórico de pagamentos e faturas', 'plans.signInHistory': 'Entre para ver seu histórico de pagamentos e faturas.', 'plans.unlimited': 'Candidaturas ilimitadas / mês', 'plans.application': 'candidatura', 'plans.applications': 'candidaturas', 'plans.fullMarketplace': 'Marketplace completo e filtros', 'plans.tracking': 'Acompanhamento de candidaturas em tempo real', 'plans.current': 'Atual', 'plans.popular': 'Popular', 'plans.active': 'Plano ativo', 'plans.included': 'Incluído por padrão', 'plans.upgrade': 'Mudar para', 'plans.noPayments': 'Ainda não há pagamentos.', 'plans.date': 'Data', 'plans.purpose': 'Finalidade', 'plans.amount': 'Valor', 'plans.status': 'Estado', 'plans.order': 'Pedido Razorpay', 'plans.reference': 'Referência'
    },
    zh: {
      'nav.internships': '实习',
      'nav.jobs': '全职工作',
      'nav.publicSpace': '社区动态',
      'nav.resumeBuilder': '简历制作',
      'nav.plans': '订阅方案',
      'nav.login': '登录',
      'nav.register': '注册',
      'nav.dashboard': '控制台',
      'nav.security': '账户安全',
      'nav.admin': '管理后台',
      'nav.notifications': '通知',
      'nav.logout': '退出登录',
      'hero.title': '通过经过验证的实习与校招职位开启职业生涯',
      'hero.subtitle': '直接向招聘团队申请远程、混合及线下机会。',
      'search.internships': '实习',
      'search.jobs': '应届职位',
      'search.keywordPlaceholder': '搜索岗位、公司或技能',
      'search.locationPlaceholder': '城市或远程',
      'search.button': '搜索',
      'section.categories': '热门分类',
      'section.featured': '精选实习',
      'section.recent': '最新发布',
      'section.remote': '远程实习',
      'section.partTime': '兼职机会',
      'section.companies': '在招企业',
      'section.resources': '求职资源',
      'action.viewAll': '查看全部',
      'action.viewDetails': '查看详情',
      'action.applyNow': '立即申请',
      'action.save': '收藏',
      'action.saved': '已收藏',
      'action.submit': '提交',
      'action.cancel': '取消',
      'action.verifyOtp': '验证 OTP',
      'auth.loginTitle': '登录 InternConnect',
      'auth.registerTitle': '创建 InternConnect 账户',
      'auth.email': '电子邮箱',
      'auth.password': '密码',
      'auth.forgot': '忘记密码？',
      'msg.loading': '加载中...',
      'msg.noResults': '未找到匹配的机会。',
      'msg.apiOffline': '后端 API 当前不可用，请在 8080 端口启动 Spring Boot 服务。',
      'msg.frenchOtpTitle': '切换至法语需验证邮箱',
      'msg.frenchOtpDesc': '出于安全考虑，切换到法语需要完成邮箱 OTP 验证。',
      'msg.requiredField': '此项为必填项。',
      'msg.invalidEmail': '请输入有效的邮箱地址。',
      'plans.heading': '订阅方案与账单', 'plans.description': '每月申请额度由服务器执行。付款通过 Razorpay 安全处理。', 'plans.history': '付款与发票记录', 'plans.signInHistory': '登录后查看付款记录和发票。', 'plans.unlimited': '每月无限次申请', 'plans.application': '次申请', 'plans.applications': '次申请', 'plans.fullMarketplace': '完整职位市场与筛选', 'plans.tracking': '实时申请跟踪', 'plans.current': '当前', 'plans.popular': '热门', 'plans.active': '当前方案', 'plans.included': '默认包含', 'plans.upgrade': '升级至', 'plans.noPayments': '暂无付款记录。', 'plans.date': '日期', 'plans.purpose': '用途', 'plans.amount': '金额', 'plans.status': '状态', 'plans.order': 'Razorpay 订单', 'plans.reference': '参考编号'
    },
    fr: {
      'nav.internships': 'Stages',
      'nav.jobs': 'Emplois',
      'nav.publicSpace': 'Espace Public',
      'nav.resumeBuilder': 'Créer un CV',
      'nav.plans': 'Abonnements',
      'nav.login': 'Connexion',
      'nav.register': 'Inscription',
      'nav.dashboard': 'Tableau de bord',
      'nav.security': 'Sécurité',
      'nav.admin': 'Admin',
      'nav.notifications': 'Notifications',
      'nav.logout': 'Déconnexion',
      'hero.title': 'Lancez votre carrière avec des stages vérifiés et premiers emplois',
      'hero.subtitle': 'Découvrez des offres en télétravail, hybrides et sur site directement auprès des recruteurs.',
      'search.internships': 'Stages',
      'search.jobs': 'Emplois juniors',
      'search.keywordPlaceholder': 'Rechercher un poste, une entreprise ou une compétence',
      'search.locationPlaceholder': 'Ville ou Télétravail',
      'search.button': 'Rechercher',
      'section.categories': 'Catégories populaires',
      'section.featured': 'Stages en vedette',
      'section.recent': 'Publiés récemment',
      'section.remote': 'Télétravail',
      'section.partTime': 'Temps partiel',
      'section.companies': 'Entreprises qui recrutent',
      'section.resources': 'Ressources carrière',
      'action.viewAll': 'Voir tout',
      'action.viewDetails': 'Voir les détails',
      'action.applyNow': 'Postuler',
      'action.save': 'Enregistrer',
      'action.saved': 'Enregistré',
      'action.submit': 'Soumettre',
      'action.cancel': 'Annuler',
      'action.verifyOtp': 'Vérifier OTP',
      'auth.loginTitle': 'Connexion à InternConnect',
      'auth.registerTitle': 'Créer votre compte InternConnect',
      'auth.email': 'Adresse e-mail',
      'auth.password': 'Mot de passe',
      'auth.forgot': 'Mot de passe oublié ?',
      'msg.loading': 'Chargement...',
      'msg.noResults': 'Aucune opportunité correspondante.',
      'msg.apiOffline': 'API backend inaccessible. Démarrez Spring Boot sur le port 8080.',
      'msg.frenchOtpTitle': 'Vérifiez votre e-mail pour activer le français',
      'msg.frenchOtpDesc': 'Le passage au français nécessite une vérification OTP par e-mail.',
      'msg.requiredField': 'Ce champ est obligatoire.',
      'msg.invalidEmail': 'Veuillez saisir une adresse e-mail valide.',
      'plans.heading': 'Abonnements et facturation', 'plans.description': 'Les quotas mensuels de candidatures sont appliqués côté serveur. Les paiements sont traités en toute sécurité par Razorpay.', 'plans.history': 'Historique des paiements et factures', 'plans.signInHistory': 'Connectez-vous pour consulter vos paiements et factures.', 'plans.unlimited': 'Candidatures illimitées / mois', 'plans.application': 'candidature', 'plans.applications': 'candidatures', 'plans.fullMarketplace': 'Marché complet et filtres', 'plans.tracking': 'Suivi des candidatures en temps réel', 'plans.current': 'Actuel', 'plans.popular': 'Populaire', 'plans.active': 'Forfait actif', 'plans.included': 'Inclus par défaut', 'plans.upgrade': 'Passer à', 'plans.noPayments': 'Aucun paiement pour le moment.', 'plans.date': 'Date', 'plans.purpose': 'Objet', 'plans.amount': 'Montant', 'plans.status': 'Statut', 'plans.order': 'Commande Razorpay', 'plans.reference': 'Référence'
    }
  };

  function getLang() {
    const saved = localStorage.getItem('ic_lang') || 'en';
    return dict[saved] ? saved : 'en';
  }

  function setLang(code) {
    if (!dict[code]) return;
    localStorage.setItem('ic_lang', code);
    document.documentElement.lang = code;
    applyTranslations();
    window.dispatchEvent(new Event('ic:languagechange'));
  }

  function t(key) {
    const lang = getLang();
    return (dict[lang] && dict[lang][key]) || dict.en[key] || key;
  }

  // Page-wide static UI translations. Text authored by users or returned by the API
  // is deliberately not translated; only known interface copy is changed.
  const pageCopy = {
    'Public Space': ['Espacio Público','पब्लिक स्पेस','Espaço Público','公共空间','Espace public'],
    'Student community feed with configurable connection-based daily posting limits.': ['Feed de la comunidad estudiantil con límites diarios según conexiones.','कनेक्शन के आधार पर दैनिक पोस्ट सीमा वाला छात्र समुदाय फ़ीड।','Feed da comunidade estudantil com limites diários baseados em conexões.','学生社区动态，发帖上限取决于好友连接数。','Fil communautaire étudiant avec limites quotidiennes selon les connexions.'],
    'Sign in to check your daily posting quota and share updates with connections.': ['Inicia sesión para consultar tu límite diario y compartir novedades.','दैनिक पोस्ट सीमा देखने और अपडेट साझा करने के लिए लॉगिन करें।','Entre para consultar seu limite diário e compartilhar atualizações.','登录以查看每日发帖额度并分享动态。','Connectez-vous pour consulter votre quota quotidien et partager des actualités.'],
    'Share a project, question, or milestone': ['Comparte un proyecto, una pregunta o un logro','प्रोजेक्ट, सवाल या उपलब्धि साझा करें','Compartilhe um projeto, pergunta ou conquista','分享项目、问题或里程碑','Partagez un projet, une question ou une étape importante'],
    'Share a project update, interview tip, or career question...': ['Comparte una actualización, consejo de entrevista o pregunta profesional...','प्रोजेक्ट अपडेट, इंटरव्यू टिप या करियर सवाल साझा करें...','Compartilhe uma atualização, dica de entrevista ou pergunta de carreira...','分享项目进展、面试建议或职业问题...','Partagez une actualité de projet, un conseil d’entretien ou une question de carrière...'],
    'Mention a student by typing @ followed by their name, then select a result.': ['Menciona a un estudiante escribiendo @ y su nombre, y selecciona un resultado.','@ के बाद छात्र का नाम लिखकर उसे मेंशन करें और परिणाम चुनें।','Mencione um estudante digitando @ seguido do nome e selecione um resultado.','输入 @ 和学生姓名进行提及，然后选择结果。','Mentionnez un étudiant en saisissant @ suivi de son nom, puis choisissez un résultat.'],
    'Public': ['Público','सार्वजनिक','Público','公开','Public'],
    'Connections only': ['Solo conexiones','केवल कनेक्शन','Somente conexões','仅好友可见','Connexions uniquement'],
    'Attach Image/Video': ['Adjuntar imagen/vídeo','छवि/वीडियो जोड़ें','Anexar imagem/vídeo','添加图片/视频','Joindre une image/vidéo'],
    'Publish Post': ['Publicar','पोस्ट प्रकाशित करें','Publicar postagem','发布帖子','Publier'],
    'Search a hashtag, e.g. internships': ['Buscar un hashtag, p. ej., internships','हैशटैग खोजें, जैसे internships','Buscar uma hashtag, ex.: internships','搜索话题标签，例如 internships','Rechercher un hashtag, ex. stages'],
    'Search hashtag': ['Buscar hashtag','हैशटैग खोजें','Buscar hashtag','搜索话题标签','Rechercher le hashtag'],
    'Clear': ['Borrar','साफ़ करें','Limpar','清除','Effacer'],
    'Find Students': ['Buscar estudiantes','छात्र खोजें','Encontrar estudantes','查找学生','Trouver des étudiants'],
    'Search name or skill': ['Buscar nombre o habilidad','नाम या कौशल खोजें','Buscar nome ou habilidade','搜索姓名或技能','Rechercher un nom ou une compétence'],
    'Search to connect with peers.': ['Busca para conectar con otros estudiantes.','अन्य छात्रों से जुड़ने के लिए खोजें।','Pesquise para se conectar com colegas.','搜索并与同学建立联系。','Recherchez des étudiants pour créer des liens.'],
    'Pending Requests': ['Solicitudes pendientes','लंबित अनुरोध','Solicitações pendentes','待处理请求','Demandes en attente'],
    'Sign in to view requests.': ['Inicia sesión para ver las solicitudes.','अनुरोध देखने के लिए लॉगिन करें।','Entre para ver as solicitações.','登录以查看请求。','Connectez-vous pour voir les demandes.'],
    'My Connections': ['Mis conexiones','मेरे कनेक्शन','Minhas conexões','我的好友','Mes connexions'],
    'Sign in to view connections.': ['Inicia sesión para ver tus conexiones.','कनेक्शन देखने के लिए लॉगिन करें।','Entre para ver suas conexões.','登录以查看好友。','Connectez-vous pour voir vos connexions.'],
    'Internships': ['Pasantías','इंटर्नशिप','Estágios','实习','Stages'],
    'Jobs': ['Empleos','नौकरियाँ','Vagas','工作','Emplois'],
    'Filters': ['Filtros','फ़िल्टर','Filtros','筛选条件','Filtres'],
    'Clear all': ['Borrar todo','सभी साफ़ करें','Limpar tudo','清除全部','Tout effacer'],
    'Opportunity type': ['Tipo de oportunidad','अवसर का प्रकार','Tipo de oportunidade','机会类型','Type d’opportunité'],
    'All': ['Todo','सभी','Todos','全部','Tout'],
    'Fresher jobs': ['Empleos para principiantes','फ्रेशर नौकरियाँ','Vagas para iniciantes','应届生职位','Emplois débutants'],
    'Keyword (Title, Company, Skill)': ['Palabra clave (puesto, empresa, habilidad)','कीवर्ड (पद, कंपनी, कौशल)','Palavra-chave (cargo, empresa, habilidade)','关键词（职位、公司、技能）','Mot-clé (poste, entreprise, compétence)'],
    'Category / Profile': ['Categoría / Perfil','श्रेणी / प्रोफ़ाइल','Categoria / Perfil','类别 / 个人资料','Catégorie / Profil'],
    'All categories': ['Todas las categorías','सभी श्रेणियाँ','Todas as categorias','所有类别','Toutes les catégories'],
    'Location': ['Ubicación','स्थान','Localização','地点','Lieu'],
    'Work mode': ['Modalidad de trabajo','कार्य मोड','Modalidade de trabalho','工作方式','Mode de travail'],
    'Remote': ['Remoto','रिमोट','Remoto','远程','À distance'],
    'Hybrid': ['Híbrido','हाइब्रिड','Híbrido','混合办公','Hybride'],
    'On-site': ['Presencial','ऑन-साइट','Presencial','现场办公','Sur site'],
    'Schedule': ['Horario','कार्य समय','Horário','工作安排','Planning'],
    'Full-time': ['Tiempo completo','पूर्णकालिक','Tempo integral','全职','Temps plein'],
    'Part-time': ['Medio tiempo','पार्ट-टाइम','Meio período','兼职','Temps partiel'],
    'Minimum stipend': ['Estipendio mínimo','न्यूनतम स्टाइपेंड','Bolsa mínima','最低津贴','Indemnité minimale'],
    'Any stipend': ['Cualquier estipendio','कोई भी स्टाइपेंड','Qualquer bolsa','不限津贴','Toute indemnité'],
    'Max Duration': ['Duración máxima','अधिकतम अवधि','Duração máxima','最长时长','Durée maximale'],
    'Any duration': ['Cualquier duración','कोई भी अवधि','Qualquer duração','不限时长','Toute durée'],
    'Starting From (on or before)': ['Fecha de inicio (antes o en)','शुरुआत की तारीख (या उससे पहले)','Começa em (ou antes de)','开始日期（不晚于）','Date de début (au plus tard)'],
    'Apply Filters': ['Aplicar filtros','फ़िल्टर लागू करें','Aplicar filtros','应用筛选','Appliquer les filtres'],
    'Sort by:': ['Ordenar por:','क्रमबद्ध करें:','Ordenar por:','排序方式：','Trier par :'],
    'Relevance': ['Relevancia','प्रासंगिकता','Relevância','相关性','Pertinence'],
    'Newest': ['Más recientes','नवीनतम','Mais recentes','最新','Plus récent'],
    'Application deadline': ['Fecha límite de solicitud','आवेदन की अंतिम तिथि','Prazo de inscrição','申请截止日期','Date limite de candidature'],
    'Highest stipend': ['Mayor estipendio','सबसे अधिक स्टाइपेंड','Maior bolsa','最高津贴','Indemnité la plus élevée'],
    'Login': ['Iniciar sesión','लॉगिन','Entrar','登录','Connexion'],
    'Register': ['Registrarse','रजिस्टर','Cadastrar','注册','Inscription'],
    'Account Recovery': ['Recuperación de cuenta','खाता रिकवरी','Recuperação de conta','账户恢复','Récupération du compte'],
    'Email address': ['Correo electrónico','ईमेल पता','Endereço de e-mail','电子邮箱','Adresse e-mail'],
    'Password': ['Contraseña','पासवर्ड','Senha','密码','Mot de passe'],
    'Sign In': ['Iniciar sesión','साइन इन करें','Entrar','登录','Se connecter'],
    'Full name': ['Nombre completo','पूरा नाम','Nome completo','姓名','Nom complet'],
    'Student': ['Estudiante','छात्र','Estudante','学生','Étudiant'],
    'Recruiter': ['Reclutador','रिक्रूटर','Recrutador','招聘人员','Recruteur'],
    'Notifications': ['Notificaciones','सूचनाएँ','Notificações','通知','Notifications'],
    'Security': ['Seguridad','सुरक्षा','Segurança','安全','Sécurité'],
    'Dashboard': ['Panel','डैशबोर्ड','Painel','控制台','Tableau de bord'],
    'Logout': ['Cerrar sesión','लॉगआउट','Sair','退出登录','Déconnexion'],
    'No posts yet': ['Aún no hay publicaciones','अभी कोई पोस्ट नहीं है','Ainda não há publicações','暂无帖子','Aucune publication'],
    'Loading live opportunities...': ['Cargando oportunidades...','लाइव अवसर लोड हो रहे हैं...','Carregando oportunidades...','正在加载实时机会...','Chargement des opportunités...'],
    'View all': ['Ver todo','सभी देखें','Ver tudo','查看全部','Voir tout'],
    'Search opportunities': ['Buscar oportunidades','अवसर खोजें','Buscar oportunidades','搜索机会','Rechercher des opportunités'],
    'Browse by category': ['Explorar por categoría','श्रेणी के अनुसार देखें','Explorar por categoria','按类别浏览','Parcourir par catégorie'],
    'Featured opportunities': ['Oportunidades destacadas','चुनिंदा अवसर','Oportunidades em destaque','精选机会','Opportunités à la une'],
    'How InternConnect works': ['Cómo funciona InternConnect','InternConnect कैसे काम करता है','Como funciona o InternConnect','InternConnect 的使用方式','Comment fonctionne InternConnect'],
    'Create your profile': ['Crea tu perfil','अपनी प्रोफ़ाइल बनाएँ','Crie seu perfil','创建个人资料','Créer votre profil'],
    'Build an ATS-ready resume': ['Crea un CV compatible con ATS','ATS-अनुकूल रिज़्यूमे बनाएँ','Crie um currículo compatível com ATS','制作适合 ATS 的简历','Créer un CV compatible ATS'],
    'Apply to verified listings': ['Solicita ofertas verificadas','सत्यापित लिस्टिंग पर आवेदन करें','Candidate-se a vagas verificadas','申请经过验证的职位','Postuler aux offres vérifiées'],
    'Track every status': ['Sigue cada estado','हर स्थिति ट्रैक करें','Acompanhe cada status','跟踪每项申请状态','Suivre chaque statut'],
    'For students': ['Para estudiantes','छात्रों के लिए','Para estudantes','面向学生','Pour les étudiants'],
    'For recruiters': ['Para reclutadores','रिक्रूटर्स के लिए','Para recrutadores','面向招聘人员','Pour les recruteurs']
  };
  const originalText = new WeakMap();
  const originalAttrs = new WeakMap();
  const langIndex = { es: 0, hi: 1, pt: 2, zh: 3, fr: 4 };

  function translateTextNode(node, lang) {
    if (!originalText.has(node)) originalText.set(node, node.nodeValue);
    const source = originalText.get(node);
    const trimmed = source.trim();
    if (!trimmed) return;
    const translated = lang === 'en' ? source : (pageCopy[trimmed]?.[langIndex[lang]] || source);
    if (node.nodeValue !== translated) node.nodeValue = translated;
  }

  function translateElementAttributes(el, lang) {
    const names = ['placeholder', 'title', 'aria-label'];
    if (!originalAttrs.has(el)) originalAttrs.set(el, {});
    const saved = originalAttrs.get(el);
    names.forEach((name) => {
      const value = el.getAttribute(name);
      if (value && !Object.prototype.hasOwnProperty.call(saved, name)) saved[name] = value;
      const source = saved[name];
      if (!source) return;
      const translated = lang === 'en' ? source : (pageCopy[source]?.[langIndex[lang]] || source);
      if (value !== translated) el.setAttribute(name, translated);
    });
  }

  function applyTranslations(root = document) {
    const lang = getLang();
    root.querySelectorAll('[data-i18n]').forEach((el) => {
      el.textContent = t(el.getAttribute('data-i18n'));
    });
    root.querySelectorAll('[data-i18n-placeholder]').forEach((el) => {
      el.setAttribute('placeholder', t(el.getAttribute('data-i18n-placeholder')));
    });
    const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT);
    const nodes = [];
    while (walker.nextNode()) nodes.push(walker.currentNode);
    nodes.forEach((node) => {
      if (node.parentElement?.closest('script,style,code,pre,[data-i18n]')) return;
      translateTextNode(node, lang);
    });
    root.querySelectorAll('input,textarea,button,a,select,[title],[aria-label]').forEach((el) => translateElementAttributes(el, lang));
  }

  let observerStarted = false;
  function observeDynamicContent() {
    if (observerStarted || !document.body) return;
    observerStarted = true;
    const observer = new MutationObserver((records) => {
      const lang = getLang();
      records.forEach((record) => {
        record.addedNodes.forEach((node) => {
          if (node.nodeType === Node.TEXT_NODE) {
            if (!node.parentElement?.closest('script,style,code,pre,[data-i18n]')) translateTextNode(node, lang);
          } else if (node.nodeType === Node.ELEMENT_NODE) {
            applyTranslations(node);
          }
        });
      });
    });
    observer.observe(document.body, { childList: true, subtree: true });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', observeDynamicContent, { once: true });
  else observeDynamicContent();

  return { getLang, setLang, t, applyTranslations, dict };
})();
