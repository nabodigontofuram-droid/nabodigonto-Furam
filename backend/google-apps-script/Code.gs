/**
 * নবদিগন্ত ফোরাম (Nabodigonto Forum) — Google Apps Script Backend
 * Bound to Google Sheets
 *
 * Required Sheets:
 *   00_Users | 01_Members | 02_Monthly_Deposit | 03_Main_Fund
 *   04_Expenses | 05_Settings (Active Year at B5) | 06_Audit_Log | 07_Notices
 *
 * Drive Folder ID for member PDF application forms:
 *   1DCQVtAf2c4W0gTiwSoxkuKbPd83C2GMB (Pattern: NF-004_Name_ফর্ম.pdf)
 */

const CONFIG = {
  APP_NAME: 'নবদিগন্ত ফোরাম',
  WEB_APP_URL: 'https://script.google.com/macros/s/AKfycbxMJVA0vC9teCvS3HVL5dPpn7vlfhCH5WgYys05e-Gp7YYpQvxPTLUyO1vCKBRFA-9Rsg/exec',
  SHEETS: {
    USERS: '00_Users',
    MEMBERS: '01_Members',
    DEPOSITS: '02_Monthly_Deposit',
    MAIN_FUND: '03_Main_Fund',
    EXPENSES: '04_Expenses',
    SETTINGS: '05_Settings',
    AUDIT: '06_Audit_Log',
    NOTICES: '07_Notices',
    PIN_HANDOUT: 'PIN_Handout',
  },
  DRIVE_FOLDER_ID: '1DCQVtAf2c4W0gTiwSoxkuKbPd83C2GMB',
  MAX_FAILED_ATTEMPTS: 5,
  LOCK_DURATION_MINUTES: 15,
  SESSION_TTL_SECONDS: 6 * 60 * 60, // 6 hours
  LOCK_TIMEOUT_MS: 20000,
  PEPPER_PROP_KEY: 'NF_PIN_PEPPER_V1',
  DEFAULT_RATE_PER_SHARE: 500,
  DEFAULT_ADMISSION_FEE: 1000,
};

// =====================================================================
// SHEET MENU & ADMIN UTILITIES
// =====================================================================

function onOpen() {
  SpreadsheetApp.getUi()
    .createMenu('Nabodigonto')
    .addItem('Initialize / Repair Sheets', 'setupSheets')
    .addSeparator()
    .addItem('Generate Missing PINs (PIN_Handout)', 'generatePins')
    .addItem('Reset Selected Member PIN', 'resetSelectedPin')
    .addSeparator()
    .addItem('Sync Members from Drive Folder', 'syncMembersFromFolder')
    .addToUi();
}

function setupSheets() {
  const ss = SpreadsheetApp.getActiveSpreadsheet();

  ensureSheetWithHeaders_(ss, CONFIG.SHEETS.USERS, [
    'member_id', 'name', 'role', 'pin_hash', 'salt',
    'failed_attempts', 'locked_until', 'status', 'updated_at',
  ]);

  ensureSheetWithHeaders_(ss, CONFIG.SHEETS.MEMBERS, [
    'member_id', 'name', 'phone', 'shares', 'join_date',
    'admission_fee', 'form_url', 'status', 'notes',
  ]);

  ensureSheetWithHeaders_(ss, CONFIG.SHEETS.DEPOSITS, [
    'year', 'member_id', 'month', 'shares', 'due_amount',
    'paid_amount', 'payment_date', 'receipt_ref', 'recorded_by', 'updated_at',
  ]);

  ensureSheetWithHeaders_(ss, CONFIG.SHEETS.EXPENSES, [
    'expense_id', 'date', 'description', 'type', 'amount',
    'status', 'created_by', 'reviewed_by', 'reviewed_at', 'review_note',
  ]);

  ensureSheetWithHeaders_(ss, CONFIG.SHEETS.AUDIT, [
    'timestamp', 'actor_id', 'role', 'action', 'target', 'details', 'status',
  ]);

  ensureSheetWithHeaders_(ss, CONFIG.SHEETS.NOTICES, [
    'notice_id', 'title', 'body', 'author_id', 'author_name', 'created_at', 'published',
  ]);

  // 05_Settings — MUST keep Active Year at cell B5
  let settings = ss.getSheetByName(CONFIG.SHEETS.SETTINGS);
  if (!settings) {
    settings = ss.insertSheet(CONFIG.SHEETS.SETTINGS);
  }
  if (settings.getRange('A1').getValue() === '') {
    settings.getRange('A1:C7').setValues([
      ['Setting Key', 'Value', 'Notes'],
      ['Organization Name', 'নবদিগন্ত ফোরাম', 'Display title'],
      ['Organization Subtitle', 'সদস্যদের হিসাব ও তথ্য', 'Subtitle'],
      ['Monthly Rate Per Share', CONFIG.DEFAULT_RATE_PER_SHARE, 'BDT per share per month'],
      ['Active Year', new Date().getFullYear(), 'Active financial year (REQUIRED AT B5)'],
      ['Admission Fee', CONFIG.DEFAULT_ADMISSION_FEE, 'Default fee for new members'],
      ['Application Forms Folder ID', CONFIG.DRIVE_FOLDER_ID, 'Google Drive folder ID'],
    ]);
    settings.getRange('A1:C1').setFontWeight('bold').setBackground('#12263A').setFontColor('#FFFFFF');
    settings.getRange('A5:B5').setFontWeight('bold').setBackground('#FFF4E0');
    settings.autoResizeColumns(1, 3);
  }

  // 03_Main_Fund — Dynamic formulas summing deposits, admission fees, and approved expenses
  let fund = ss.getSheetByName(CONFIG.SHEETS.MAIN_FUND);
  if (!fund) {
    fund = ss.insertSheet(CONFIG.SHEETS.MAIN_FUND);
  }
  fund.getRange('A1:C6').setValues([
    ['Metric', 'Amount (BDT)', 'Formula / Source'],
    ['Total Deposits', "=SUM('02_Monthly_Deposit'!F2:F)", 'Sum of paid_amount in 02_Monthly_Deposit'],
    ['Total Admission Fees', "=SUM('01_Members'!F2:F)", 'Sum of admission_fee in 01_Members'],
    ['Total Approved Expenses', "=SUMIF('04_Expenses'!F2:F,\"APPROVED\",'04_Expenses'!E2:E)", 'Sum of APPROVED expenses'],
    ['Current Balance', '=B2+B3-B4', 'Deposits + Admission Fees - Approved Expenses'],
    ['Pending Expenses', "=SUMIF('04_Expenses'!F2:F,\"PENDING\",'04_Expenses'!E2:E)", 'Sum of PENDING expenses'],
  ]);
  fund.getRange('A1:C1').setFontWeight('bold').setBackground('#2E6B50').setFontColor('#FFFFFF');
  fund.getRange('B2:B6').setNumberFormat('#,##0.00');
  fund.getRange('A5:B5').setFontWeight('bold').setBackground('#E4F1EB');
  fund.autoResizeColumns(1, 3);

  ensurePepper_();
  appendAudit_('SYSTEM', 'SYSTEM', 'SETUP_SHEETS', 'ALL', 'Sheets initialized/verified', 'SUCCESS');
  SpreadsheetApp.getUi().alert('Nabodigonto Forum sheets are ready! Active Year is set at 05_Settings!B5.');
}

/**
 * Generates random 6-digit PINs for all active users in 00_Users who have no pin_hash.
 * Writes salted SHA-256 hashes ONLY to 00_Users and outputs plaintext PINs to a temporary
 * PIN_Handout sheet with a mandatory deletion warning.
 */
function generatePins() {
  const ss = SpreadsheetApp.getActiveSpreadsheet();
  const sheet = ss.getSheetByName(CONFIG.SHEETS.USERS);
  if (!sheet) {
    SpreadsheetApp.getUi().alert('00_Users sheet not found. Run "Initialize / Repair Sheets" first.');
    return;
  }

  const data = sheet.getDataRange().getValues();
  const handoutRows = [];
  const now = new Date().toISOString();

  for (let i = 1; i < data.length; i++) {
    const memberId = String(data[i][0] || '').trim().toUpperCase();
    const name = String(data[i][1] || '').trim();
    const existingHash = String(data[i][3] || '').trim();
    if (!memberId || existingHash) continue;

    const pin = generateRandomPin_();
    const salt = Utilities.getUuid().replace(/-/g, '').slice(0, 16);
    const hash = hashPin_(memberId, pin, salt);

    sheet.getRange(i + 1, 4, 1, 6).setValues([[hash, salt, 0, '', 'ACTIVE', now]]);
    handoutRows.push([memberId, name, pin, now]);
  }

  if (handoutRows.length === 0) {
    SpreadsheetApp.getUi().alert('All existing users in 00_Users already have PIN hashes.');
    return;
  }

  writePinHandoutSheet_(ss, handoutRows);
  appendAudit_('SHEET_ADMIN', 'ADMIN', 'GENERATE_PINS', '00_Users', `Generated ${handoutRows.length} PIN(s)`, 'SUCCESS');

  SpreadsheetApp.getUi().alert(
    `WARNING — SECURITY NOTICE\n\n` +
    `${handoutRows.length} new 6-digit PIN(s) were written to "${CONFIG.SHEETS.PIN_HANDOUT}".\n` +
    `Distribute them privately to each member and DELETE the "${CONFIG.SHEETS.PIN_HANDOUT}" sheet immediately!`
  );
}

/**
 * Resets the PIN of the currently selected member row in 00_Users or 01_Members.
 */
function resetSelectedPin() {
  const ss = SpreadsheetApp.getActiveSpreadsheet();
  const activeSheet = ss.getActiveSheet();
  const activeRow = activeSheet.getActiveRange().getRow();

  if (activeRow < 2 || (activeSheet.getName() !== CONFIG.SHEETS.USERS && activeSheet.getName() !== CONFIG.SHEETS.MEMBERS)) {
    SpreadsheetApp.getUi().alert('Select a member row (row 2+) in 00_Users or 01_Members first.');
    return;
  }

  const memberId = String(activeSheet.getRange(activeRow, 1).getValue() || '').trim().toUpperCase();
  if (!memberId) {
    SpreadsheetApp.getUi().alert('Selected row does not contain a valid Member ID in column A.');
    return;
  }

  const ui = SpreadsheetApp.getUi();
  const confirm = ui.alert(
    'Reset Member PIN',
    `Reset 6-digit PIN for ${memberId}?\nA temporary "${CONFIG.SHEETS.PIN_HANDOUT}" sheet will be created — delete it right after handing out the PIN.`,
    ui.ButtonSet.YES_NO
  );
  if (confirm !== ui.Button.YES) return;

  const usersSheet = ss.getSheetByName(CONFIG.SHEETS.USERS);
  const usersData = usersSheet.getDataRange().getValues();
  let foundRow = -1;
  let memberName = String(activeSheet.getRange(activeRow, 2).getValue() || '').trim();

  for (let i = 1; i < usersData.length; i++) {
    if (String(usersData[i][0] || '').trim().toUpperCase() === memberId) {
      foundRow = i + 1;
      memberName = String(usersData[i][1] || memberName);
      break;
    }
  }

  const pin = generateRandomPin_();
  const salt = Utilities.getUuid().replace(/-/g, '').slice(0, 16);
  const hash = hashPin_(memberId, pin, salt);
  const now = new Date().toISOString();

  if (foundRow > 0) {
    usersSheet.getRange(foundRow, 4, 1, 6).setValues([[hash, salt, 0, '', 'ACTIVE', now]]);
  } else {
    usersSheet.appendRow([memberId, memberName, 'MEMBER', hash, salt, 0, '', 'ACTIVE', now]);
  }

  // Clear brute-force lockout cache for this member
  CacheService.getScriptCache().remove(`lock_${memberId}`);
  CacheService.getScriptCache().remove(`fail_${memberId}`);

  writePinHandoutSheet_(ss, [[memberId, memberName, pin, now]]);
  appendAudit_('SHEET_ADMIN', 'ADMIN', 'RESET_PIN', memberId, 'PIN reset via menu', 'SUCCESS');

  ui.alert(
    `PIN RESET COMPLETE — DELETE "${CONFIG.SHEETS.PIN_HANDOUT}" AFTER USE\n\n` +
    `New temporary PIN for ${memberId} is shown in "${CONFIG.SHEETS.PIN_HANDOUT}".\n` +
    `Do NOT leave that sheet in this spreadsheet.`
  );
}

/**
 * Scans Drive folder 1DCQVtAf2c4W0gTiwSoxkuKbPd83C2GMB for PDF files matching:
 *   NF-004_Name_ফর্ম.pdf
 * Upserts into 01_Members and ensures a corresponding row exists in 00_Users.
 */
function syncMembersFromFolder() {
  const ss = SpreadsheetApp.getActiveSpreadsheet();
  const settings = getSettings_();
  const folderId = settings.driveFolderId || CONFIG.DRIVE_FOLDER_ID;
  const membersSheet = ss.getSheetByName(CONFIG.SHEETS.MEMBERS);
  const usersSheet = ss.getSheetByName(CONFIG.SHEETS.USERS);

  if (!membersSheet || !usersSheet) {
    SpreadsheetApp.getUi().alert('Run "Initialize / Repair Sheets" first.');
    return;
  }

  const folder = DriveApp.getFolderById(folderId);
  const files = folder.getFilesByType(MimeType.PDF);
  const pattern = /^(NF-\d{3,})_(.+?)_(?:ফর্ম|form)\.pdf$/i;

  const existingMembers = membersSheet.getDataRange().getValues();
  const memberIndex = {};
  for (let i = 1; i < existingMembers.length; i++) {
    const id = String(existingMembers[i][0] || '').trim().toUpperCase();
    if (id) memberIndex[id] = i + 1;
  }

  const existingUsers = usersSheet.getDataRange().getValues();
  const userSet = {};
  for (let i = 1; i < existingUsers.length; i++) {
    const id = String(existingUsers[i][0] || '').trim().toUpperCase();
    if (id) userSet[id] = true;
  }

  let added = 0;
  let updated = 0;
  const todayIso = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');

  while (files.hasNext()) {
    const file = files.next();
    const fileName = file.getName().trim();
    const match = fileName.match(pattern);
    if (!match) continue;

    const memberId = match[1].toUpperCase();
    const parsedName = match[2].replace(/_/g, ' ').trim();
    const formUrl = file.getUrl();

    if (memberIndex[memberId]) {
      const row = memberIndex[memberId];
      // Only update form_url and name if blank, preserving admin edits
      membersSheet.getRange(row, 7).setValue(formUrl);
      if (!membersSheet.getRange(row, 2).getValue()) {
        membersSheet.getRange(row, 2).setValue(parsedName);
      }
      updated++;
    } else {
      membersSheet.appendRow([
        memberId,
        parsedName,
        '',
        1,
        todayIso,
        settings.admissionFee,
        formUrl,
        'ACTIVE',
        `Synced from Drive: ${fileName}`,
      ]);
      added++;
    }

    if (!userSet[memberId]) {
      usersSheet.appendRow([
        memberId, parsedName, 'MEMBER', '', '', 0, '', 'ACTIVE', new Date().toISOString(),
      ]);
      userSet[memberId] = true;
    }
  }

  appendAudit_(
    'SHEET_ADMIN', 'ADMIN', 'SYNC_DRIVE_FOLDER', folderId,
    `Added ${added}, updated ${updated}`, 'SUCCESS'
  );
  SpreadsheetApp.getUi().alert(`Sync complete!\nAdded: ${added} member(s)\nUpdated URLs: ${updated} member(s)\n\nIf new users were added, run "Generate Missing PINs" from the Nabodigonto menu.`);
}

// =====================================================================
// WEB APP API ROUTER (doGet / doPost)
// =====================================================================

function doGet(e) {
  const action = (e && e.parameter && e.parameter.action) ? String(e.parameter.action) : 'ping';
  if (action === 'ping') {
    const settings = getSettings_();
    return jsonResponse_({
      ok: true,
      app: 'নবদিগন্ত ফোরাম',
      year: settings.year,
      status: 'READY',
      serverTime: new Date().toISOString(),
    });
  }
  return jsonResponse_({ ok: false, error: 'Use POST with JSON body for API actions.' });
}

function doPost(e) {
  try {
    const raw = (e && e.postData && e.postData.contents) ? e.postData.contents : '{}';
    const body = JSON.parse(raw);
    const action = String(body.action || '').trim();

    switch (action) {
      case 'ping': {
        const s = getSettings_();
        return jsonResponse_({ ok: true, app: 'নবদিগন্ত ফোরাম', year: s.year, status: 'READY' });
      }
      case 'login':
        return handleLogin_(body);
      case 'logout':
        return handleLogout_(body);
      case 'getDashboard':
      case 'getBootstrap':
        return withAuth_(body, false, (session) => handleGetBootstrap_(session));
      case 'getMyDeposits':
        return withAuth_(body, false, (session) => handleGetMyDeposits_(session, body));
      case 'getFund':
        return withAuth_(body, false, (session) => handleGetFund_(session, body));
      case 'getMembers':
        return withAuth_(body, false, (session) => handleGetMembers_(session, body));
      case 'getNotices':
        return withAuth_(body, false, () => handleGetNotices_());
      case 'adminMarkPaid':
      case 'recordDeposit':
        return withAuth_(body, true, (session) => handleRecordDeposit_(session, body));
      case 'adminAddExpense':
      case 'addExpense':
        return withAuth_(body, true, (session) => handleAddExpense_(session, body));
      case 'adminSetExpenseStatus':
      case 'reviewExpense':
        return withAuth_(body, true, (session) => handleReviewExpense_(session, body));
      case 'adminAddNotice':
      case 'publishNotice':
        return withAuth_(body, true, (session) => handlePublishNotice_(session, body));
      default:
        return jsonResponse_({ ok: false, error: `Unknown action: ${action}` });
    }
  } catch (err) {
    return jsonResponse_({
      ok: false,
      error: err && err.message ? err.message : 'সার্ভারে ত্রুটি ঘটেছে।',
    });
  }
}

// =====================================================================
// AUTHENTICATION & SECURITY (SHA-256 salted PIN + Lockout + Cache Token)
// =====================================================================

function handleLogin_(body) {
  const memberId = String(body.memberId || '').trim().toUpperCase();
  const pin = String(body.pin || '').trim();

  if (!memberId || !/^\d{6}$/.test(pin)) {
    return jsonResponse_({
      ok: false,
      error: 'সঠিক সদস্য আইডি ও ৬ সংখ্যার পিন দিন।',
    });
  }

  const cache = CacheService.getScriptCache();
  const lockKey = `lock_${memberId}`;
  const lockedUntilMs = Number(cache.get(lockKey) || 0);
  if (lockedUntilMs > Date.now()) {
    const minsLeft = Math.max(1, Math.ceil((lockedUntilMs - Date.now()) / 60000));
    appendAudit_(memberId, 'UNKNOWN', 'LOGIN_BLOCKED', memberId, `Locked (${minsLeft}m left)`, 'LOCKED');
    return jsonResponse_({
      ok: false,
      locked: true,
      error: `অনেকবার ভুল পিনের কারণে অ্যাকাউন্ট লক রয়েছে। ${minsLeft} মিনিট পর আবার চেষ্টা করুন।`,
    });
  }

  const ss = SpreadsheetApp.getActiveSpreadsheet();
  const usersSheet = ss.getSheetByName(CONFIG.SHEETS.USERS);
  const rows = usersSheet.getDataRange().getValues();
  let userRowIndex = -1;
  let userRow = null;

  for (let i = 1; i < rows.length; i++) {
    if (String(rows[i][0] || '').trim().toUpperCase() === memberId) {
      userRowIndex = i + 1;
      userRow = rows[i];
      break;
    }
  }

  if (!userRow) {
    appendAudit_(memberId, 'UNKNOWN', 'LOGIN_FAILED', memberId, 'User not found', 'FAILED');
    return jsonResponse_({ ok: false, error: 'সদস্য আইডি বা পিন সঠিক নয়।' });
  }

  const role = String(userRow[2] || 'MEMBER').trim().toUpperCase();
  const storedHash = String(userRow[3] || '').trim();
  const salt = String(userRow[4] || '').trim();
  const sheetLockedUntil = userRow[6] ? new Date(userRow[6]).getTime() : 0;
  const status = String(userRow[7] || 'ACTIVE').trim().toUpperCase();

  if (status !== 'ACTIVE') {
    return jsonResponse_({ ok: false, error: 'এই অ্যাকাউন্টটি নিষ্ক্রিয় আছে।' });
  }

  if (sheetLockedUntil > Date.now()) {
    const minsLeft = Math.max(1, Math.ceil((sheetLockedUntil - Date.now()) / 60000));
    return jsonResponse_({
      ok: false,
      locked: true,
      error: `অ্যাকাউন্ট লক রয়েছে। ${minsLeft} মিনিট পর আবার চেষ্টা করুন।`,
    });
  }

  if (!storedHash || !salt) {
    return jsonResponse_({
      ok: false,
      error: 'এই সদস্যের পিন এখনও সেট করা হয়নি। অ্যাডমিনের সাথে যোগাযোগ করুন।',
    });
  }

  const computedHash = hashPin_(memberId, pin, salt);
  if (!constantTimeEquals_(computedHash, storedHash)) {
    const failCount = Number(userRow[5] || 0) + 1;
    if (failCount >= CONFIG.MAX_FAILED_ATTEMPTS) {
      const unlockAt = Date.now() + CONFIG.LOCK_DURATION_MINUTES * 60 * 1000;
      cache.put(lockKey, String(unlockAt), CONFIG.LOCK_DURATION_MINUTES * 60);
      usersSheet.getRange(userRowIndex, 6, 1, 2).setValues([[failCount, new Date(unlockAt).toISOString()]]);
      appendAudit_(memberId, role, 'LOGIN_LOCKOUT', memberId, `Reached ${failCount} failed attempts`, 'LOCKED');
      return jsonResponse_({
        ok: false,
        locked: true,
        error: `৫ বার ভুল পিন দেওয়ায় ১৫ মিনিটের জন্য লক করা হয়েছে।`,
      });
    } else {
      usersSheet.getRange(userRowIndex, 6).setValue(failCount);
      appendAudit_(memberId, role, 'LOGIN_FAILED', memberId, `Attempt ${failCount}`, 'FAILED');
      return jsonResponse_({
        ok: false,
        error: `পিন সঠিক নয়। বাকি সুযোগ: ${CONFIG.MAX_FAILED_ATTEMPTS - failCount} বার।`,
      });
    }
  }

  // Login succeeded — reset fail counters & issue 6-hour session token in CacheService
  usersSheet.getRange(userRowIndex, 6, 1, 2).setValues([[0, '']]);
  cache.remove(lockKey);

  const tokenRaw = `${Utilities.getUuid()}-${Date.now()}-${memberId}`;
  const token = sha256Hex_(tokenRaw);
  const memberName = String(userRow[1] || memberId).trim();

  const session = {
    memberId,
    name: memberName,
    role,
    createdAt: Date.now(),
    expiresAt: Date.now() + CONFIG.SESSION_TTL_SECONDS * 1000,
  };
  cache.put(`sess_${token}`, JSON.stringify(session), CONFIG.SESSION_TTL_SECONDS);

  appendAudit_(memberId, role, 'LOGIN_SUCCESS', memberId, 'Session issued (6h)', 'SUCCESS');

  const bootstrap = buildBootstrapPayload_(session);
  return jsonResponse_({
    ok: true,
    token,
    session,
    data: bootstrap,
  });
}

function handleLogout_(body) {
  const token = String(body.token || '').trim();
  if (token) {
    const cache = CacheService.getScriptCache();
    const raw = cache.get(`sess_${token}`);
    if (raw) {
      const s = JSON.parse(raw);
      appendAudit_(s.memberId, s.role, 'LOGOUT', s.memberId, 'Token cleared', 'SUCCESS');
    }
    cache.remove(`sess_${token}`);
  }
  return jsonResponse_({ ok: true });
}

function withAuth_(body, requireAdmin, handler) {
  const token = String(body.token || '').trim();
  if (!token) {
    return jsonResponse_({ ok: false, unauthorized: true, error: 'অনুগ্রহ করে পুনরায় লগইন করুন।' });
  }
  const raw = CacheService.getScriptCache().get(`sess_${token}`);
  if (!raw) {
    return jsonResponse_({ ok: false, unauthorized: true, error: 'সেশনের মেয়াদ শেষ হয়েছে। আবার লগইন করুন।' });
  }
  const session = JSON.parse(raw);
  if (requireAdmin && session.role !== 'ADMIN') {
    appendAudit_(session.memberId, session.role, 'UNAUTHORIZED_ADMIN_CALL', body.action || '', 'Denied', 'DENIED');
    return jsonResponse_({ ok: false, forbidden: true, error: 'এই কাজটি শুধুমাত্র অ্যাডমিনের জন্য।' });
  }
  return handler(session);
}

// =====================================================================
// READ HANDLERS
// =====================================================================

function handleGetBootstrap_(session) {
  return jsonResponse_({ ok: true, data: buildBootstrapPayload_(session) });
}

function buildBootstrapPayload_(session) {
  const settings = getSettings_();
  const year = settings.year;
  return {
    settings,
    user: {
      memberId: session.memberId,
      name: session.name,
      role: session.role,
    },
    myDeposits: computeMemberDeposits_(session.memberId, year, settings.monthlyRate),
    fund: computeFundSummary_(year),
    members: computeMembersList_(year, settings.monthlyRate, session.role === 'ADMIN'),
    notices: computeNoticesList_(),
  };
}

function handleGetMyDeposits_(session, body) {
  const settings = getSettings_();
  const year = Number(body.year) || settings.year;
  const targetId = (session.role === 'ADMIN' && body.memberId)
    ? String(body.memberId).trim().toUpperCase()
    : session.memberId;
  return jsonResponse_({
    ok: true,
    data: computeMemberDeposits_(targetId, year, settings.monthlyRate),
  });
}

function handleGetFund_(session, body) {
  const settings = getSettings_();
  const year = Number(body.year) || settings.year;
  return jsonResponse_({ ok: true, data: computeFundSummary_(year) });
}

function handleGetMembers_(session, body) {
  const settings = getSettings_();
  const year = Number(body.year) || settings.year;
  return jsonResponse_({
    ok: true,
    data: computeMembersList_(year, settings.monthlyRate, session.role === 'ADMIN'),
  });
}

function handleGetNotices_() {
  return jsonResponse_({ ok: true, data: computeNoticesList_() });
}

// =====================================================================
// ADMIN WRITE HANDLERS (Role-checked + LockService + Audit Log)
// =====================================================================

function handleRecordDeposit_(session, body) {
  const lock = LockService.getScriptLock();
  lock.waitLock(CONFIG.LOCK_TIMEOUT_MS);
  try {
    const settings = getSettings_();
    const year = Number(body.year) || settings.year;
    const memberId = String(body.memberId || '').trim().toUpperCase();
    const month = Number(body.month);
    const paymentDate = String(body.paymentDate || body.date || '').trim() ||
      Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
    const receiptRef = String(body.receiptRef || body.ref || '').trim();

    if (!memberId || !(month >= 1 && month <= 12)) {
      return jsonResponse_({ ok: false, error: 'সদস্য ও সঠিক মাস (১-১২) নির্বাচন করুন।' });
    }

    const member = findMember_(memberId);
    if (!member) {
      return jsonResponse_({ ok: false, error: `সদস্য পাওয়া যায়নি: ${memberId}` });
    }

    const dueAmount = member.shares * settings.monthlyRate;
    const rawPaid = body.paidAmount !== undefined && body.paidAmount !== null ? body.paidAmount : body.amount;
    const paidAmount = (rawPaid !== undefined && rawPaid !== null && Number(rawPaid) > 0)
      ? Number(rawPaid)
      : dueAmount;

    const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.DEPOSITS);
    const data = sheet.getDataRange().getValues();
    let rowToUpdate = -1;
    for (let i = 1; i < data.length; i++) {
      if (Number(data[i][0]) === year &&
          String(data[i][1] || '').trim().toUpperCase() === memberId &&
          Number(data[i][2]) === month) {
        rowToUpdate = i + 1;
        break;
      }
    }

    const now = new Date().toISOString();
    const rowValues = [
      year, memberId, month, member.shares, dueAmount,
      paidAmount, paymentDate, receiptRef, session.memberId, now,
    ];

    if (rowToUpdate > 0) {
      sheet.getRange(rowToUpdate, 1, 1, rowValues.length).setValues([rowValues]);
    } else {
      sheet.appendRow(rowValues);
    }

    appendAudit_(
      session.memberId, session.role, 'RECORD_DEPOSIT', `${memberId}/${year}-${month}`,
      `Paid ${paidAmount} BDT, ref=${receiptRef || 'N/A'}`, 'SUCCESS'
    );

    return jsonResponse_({
      ok: true,
      message: `${member.name} (${memberId})-এর জমা সফলভাবে সংরক্ষিত হয়েছে।`,
      data: buildBootstrapPayload_(session),
    });
  } finally {
    lock.releaseLock();
  }
}

function handleAddExpense_(session, body) {
  const lock = LockService.getScriptLock();
  lock.waitLock(CONFIG.LOCK_TIMEOUT_MS);
  try {
    const date = String(body.date || '').trim() ||
      Utilities.formatDate(new Date(), Session.getScriptTimeZone(), 'yyyy-MM-dd');
    const description = String(body.description || '').trim();
    const type = String(body.type || 'অন্যান্য').trim();
    const amount = Number(body.amount);

    if (!description || !(amount > 0)) {
      return jsonResponse_({ ok: false, error: 'খরচের বিবরণ ও সঠিক পরিমাণ লিখুন।' });
    }

    const expenseId = `EXP-${Date.now().toString().slice(-6)}`;
    const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.EXPENSES);
    sheet.appendRow([
      expenseId, date, description, type, amount,
      'PENDING', session.memberId, '', '', '',
    ]);

    appendAudit_(
      session.memberId, session.role, 'ADD_EXPENSE', expenseId,
      `${type}: ${description} (${amount} BDT) -> PENDING`, 'SUCCESS'
    );

    return jsonResponse_({
      ok: true,
      message: 'নতুন খরচ অপেক্ষমাণ (Pending) তালিকায় যুক্ত হয়েছে।',
      data: buildBootstrapPayload_(session),
    });
  } finally {
    lock.releaseLock();
  }
}

function handleReviewExpense_(session, body) {
  const lock = LockService.getScriptLock();
  lock.waitLock(CONFIG.LOCK_TIMEOUT_MS);
  try {
    const expenseId = String(body.expenseId || '').trim();
    const decision = String(body.decision || body.status || '').trim().toUpperCase();
    const note = String(body.note || '').trim();

    if (!expenseId || (decision !== 'APPROVED' && decision !== 'REJECTED')) {
      return jsonResponse_({ ok: false, error: 'সঠিক খরচের আইডি ও সিদ্ধান্ত দিন।' });
    }

    const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.EXPENSES);
    const data = sheet.getDataRange().getValues();
    let targetRow = -1;
    for (let i = 1; i < data.length; i++) {
      if (String(data[i][0] || '').trim() === expenseId) {
        targetRow = i + 1;
        break;
      }
    }

    if (targetRow < 0) {
      return jsonResponse_({ ok: false, error: 'খরচটি পাওয়া যায়নি।' });
    }

    const now = new Date().toISOString();
    sheet.getRange(targetRow, 6).setValue(decision);
    sheet.getRange(targetRow, 8, 1, 3).setValues([[session.memberId, now, note]]);

    appendAudit_(
      session.memberId, session.role, `EXPENSE_${decision}`, expenseId,
      note || `Marked ${decision}`, 'SUCCESS'
    );

    return jsonResponse_({
      ok: true,
      message: decision === 'APPROVED' ? 'খরচটি অনুমোদিত হয়েছে।' : 'খরচটি প্রত্যাখ্যাত হয়েছে।',
      data: buildBootstrapPayload_(session),
    });
  } finally {
    lock.releaseLock();
  }
}

function handlePublishNotice_(session, body) {
  const lock = LockService.getScriptLock();
  lock.waitLock(CONFIG.LOCK_TIMEOUT_MS);
  try {
    const title = String(body.title || '').trim();
    const noticeBody = String(body.body || '').trim();
    if (!title || !noticeBody) {
      return jsonResponse_({ ok: false, error: 'নোটিশের শিরোনাম ও বিস্তারিত লিখুন।' });
    }

    const noticeId = `NTC-${Date.now().toString().slice(-6)}`;
    const now = new Date().toISOString();
    const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.NOTICES);
    sheet.appendRow([
      noticeId, title, noticeBody, session.memberId, session.name, now, true,
    ]);

    appendAudit_(
      session.memberId, session.role, 'PUBLISH_NOTICE', noticeId, title, 'SUCCESS'
    );

    return jsonResponse_({
      ok: true,
      message: 'নতুন নোটিশ সফলভাবে প্রকাশিত হয়েছে।',
      data: buildBootstrapPayload_(session),
    });
  } finally {
    lock.releaseLock();
  }
}

// =====================================================================
// DATA COMPUTATION HELPERS
// =====================================================================

function getSettings_() {
  const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.SETTINGS);
  const defaultYear = new Date().getFullYear();
  if (!sheet) {
    return {
      orgName: 'নবদিগন্ত ফোরাম',
      subtitle: 'সদস্যদের হিসাব ও তথ্য',
      monthlyRate: CONFIG.DEFAULT_RATE_PER_SHARE,
      year: defaultYear,
      admissionFee: CONFIG.DEFAULT_ADMISSION_FEE,
      driveFolderId: CONFIG.DRIVE_FOLDER_ID,
    };
  }
  const yearCell = Number(sheet.getRange('B5').getValue());
  const rateCell = Number(sheet.getRange('B4').getValue());
  const admCell = Number(sheet.getRange('B6').getValue());
  return {
    orgName: String(sheet.getRange('B2').getValue() || 'নবদিগন্ত ফোরাম'),
    subtitle: String(sheet.getRange('B3').getValue() || 'সদস্যদের হিসাব ও তথ্য'),
    monthlyRate: rateCell > 0 ? rateCell : CONFIG.DEFAULT_RATE_PER_SHARE,
    year: yearCell >= 2000 ? yearCell : defaultYear,
    admissionFee: admCell >= 0 ? admCell : CONFIG.DEFAULT_ADMISSION_FEE,
    driveFolderId: String(sheet.getRange('B7').getValue() || CONFIG.DRIVE_FOLDER_ID),
  };
}

function getDepositsMap_(year) {
  const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.DEPOSITS);
  const map = {};
  if (!sheet) return map;
  const rows = sheet.getDataRange().getValues();
  for (let i = 1; i < rows.length; i++) {
    if (Number(rows[i][0]) !== year) continue;
    const id = String(rows[i][1] || '').trim().toUpperCase();
    const month = Number(rows[i][2]);
    if (!id || !(month >= 1 && month <= 12)) continue;
    if (!map[id]) map[id] = {};
    map[id][month] = {
      month,
      shares: Number(rows[i][3] || 1),
      dueAmount: Number(rows[i][4] || 0),
      paidAmount: Number(rows[i][5] || 0),
      paymentDate: formatIsoCell_(rows[i][6]),
      receiptRef: String(rows[i][7] || '').trim(),
    };
  }
  return map;
}

function findMember_(memberId) {
  const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.MEMBERS);
  if (!sheet) return null;
  const rows = sheet.getDataRange().getValues();
  for (let i = 1; i < rows.length; i++) {
    const id = String(rows[i][0] || '').trim().toUpperCase();
    if (id === memberId) {
      return {
        memberId: id,
        name: String(rows[i][1] || id).trim(),
        phone: String(rows[i][2] || '').trim(),
        shares: Math.max(1, Number(rows[i][3] || 1)),
        joinDate: formatIsoCell_(rows[i][4]),
        admissionFee: Number(rows[i][5] || 0),
        formUrl: safeDriveUrl_(String(rows[i][6] || '').trim()),
        status: String(rows[i][7] || 'ACTIVE').trim(),
      };
    }
  }
  return null;
}

function computeMemberDeposits_(memberId, year, monthlyRate) {
  const member = findMember_(memberId) || {
    memberId,
    name: memberId,
    shares: 1,
    joinDate: '',
    status: 'ACTIVE',
  };
  const allDeposits = getDepositsMap_(year);
  const memberMap = allDeposits[memberId] || {};

  const months = [];
  let totalPaid = 0;
  let paidMonths = 0;

  for (let m = 1; m <= 12; m++) {
    const rec = memberMap[m];
    const due = rec && rec.dueAmount > 0 ? rec.dueAmount : member.shares * monthlyRate;
    const paidAmount = rec ? rec.paidAmount : 0;
    const isPaid = paidAmount >= due && paidAmount > 0;
    if (isPaid) paidMonths++;
    totalPaid += paidAmount;

    months.push({
      month: m,
      paid: isPaid,
      shares: rec ? rec.shares : member.shares,
      dueAmount: due,
      paidAmount,
      paymentDate: rec ? rec.paymentDate : '',
      receiptRef: rec ? rec.receiptRef : '',
    });
  }

  return {
    year,
    memberId: member.memberId,
    memberName: member.name,
    shares: member.shares,
    monthlyRate,
    totalPaid,
    paidMonths,
    totalMonths: 12,
    months,
  };
}

function computeFundSummary_(year) {
  const ss = SpreadsheetApp.getActiveSpreadsheet();
  const depositsSheet = ss.getSheetByName(CONFIG.SHEETS.DEPOSITS);
  const membersSheet = ss.getSheetByName(CONFIG.SHEETS.MEMBERS);
  const expensesSheet = ss.getSheetByName(CONFIG.SHEETS.EXPENSES);

  let totalDeposits = 0;
  const monthlyTotals = new Array(12).fill(0);

  if (depositsSheet) {
    const dRows = depositsSheet.getDataRange().getValues();
    for (let i = 1; i < dRows.length; i++) {
      const rowYear = Number(dRows[i][0]);
      const month = Number(dRows[i][2]);
      const paid = Number(dRows[i][5] || 0);
      totalDeposits += paid;
      if (rowYear === year && month >= 1 && month <= 12) {
        monthlyTotals[month - 1] += paid;
      }
    }
  }

  let admissionFees = 0;
  if (membersSheet) {
    const mRows = membersSheet.getDataRange().getValues();
    for (let i = 1; i < mRows.length; i++) {
      admissionFees += Number(mRows[i][5] || 0);
    }
  }

  let totalApprovedExpenses = 0;
  const expenses = [];
  if (expensesSheet) {
    const eRows = expensesSheet.getDataRange().getValues();
    for (let i = 1; i < eRows.length; i++) {
      const id = String(eRows[i][0] || '').trim();
      if (!id) continue;
      const status = String(eRows[i][5] || 'PENDING').trim().toUpperCase();
      const amount = Number(eRows[i][4] || 0);
      if (status === 'APPROVED') {
        totalApprovedExpenses += amount;
      }
      expenses.push({
        expenseId: id,
        date: formatIsoCell_(eRows[i][1]),
        description: String(eRows[i][2] || '').trim(),
        type: String(eRows[i][3] || 'অন্যান্য').trim(),
        amount,
        status,
        createdBy: String(eRows[i][6] || '').trim(),
        reviewedBy: String(eRows[i][7] || '').trim(),
        reviewNote: String(eRows[i][9] || '').trim(),
      });
    }
  }

  expenses.sort((a, b) => (b.date || '').localeCompare(a.date || ''));

  return {
    year,
    currentBalance: totalDeposits + admissionFees - totalApprovedExpenses,
    totalDeposits,
    totalExpenses: totalApprovedExpenses,
    admissionFees,
    monthlyDeposits: monthlyTotals.map((amount, idx) => ({ month: idx + 1, amount })),
    expenses,
  };
}

function computeMembersList_(year, monthlyRate, isAdmin) {
  const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.MEMBERS);
  if (!sheet) return [];
  const rows = sheet.getDataRange().getValues();
  const depositsMap = getDepositsMap_(year);
  const result = [];

  for (let i = 1; i < rows.length; i++) {
    const id = String(rows[i][0] || '').trim().toUpperCase();
    if (!id) continue;
    const shares = Math.max(1, Number(rows[i][3] || 1));
    const memberDep = depositsMap[id] || {};
    const monthStatuses = [];
    for (let m = 1; m <= 12; m++) {
      const rec = memberDep[m];
      const due = rec && rec.dueAmount > 0 ? rec.dueAmount : shares * monthlyRate;
      const paid = rec ? rec.paidAmount : 0;
      monthStatuses.push(paid >= due && paid > 0);
    }

    const safeUrl = isAdmin ? safeDriveUrl_(String(rows[i][6] || '').trim()) : '';

    result.push({
      memberId: id,
      name: String(rows[i][1] || id).trim(),
      shares,
      joinDate: formatIsoCell_(rows[i][4]),
      status: String(rows[i][7] || 'ACTIVE').trim(),
      monthStatuses,
      phone: isAdmin ? String(rows[i][2] || '').trim() : null,
      formUrl: isAdmin && safeUrl ? safeUrl : null,
    });
  }

  result.sort((a, b) => a.memberId.localeCompare(b.memberId));
  return result;
}

function computeNoticesList_() {
  const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.NOTICES);
  if (!sheet) return [];
  const rows = sheet.getDataRange().getValues();
  const list = [];

  for (let i = 1; i < rows.length; i++) {
    const id = String(rows[i][0] || '').trim();
    const published = rows[i][6];
    if (!id || published === false || String(published).toUpperCase() === 'FALSE') continue;
    list.push({
      noticeId: id,
      title: String(rows[i][1] || '').trim(),
      body: String(rows[i][2] || '').trim(),
      authorId: String(rows[i][3] || '').trim(),
      authorName: String(rows[i][4] || 'অ্যাডমিন').trim(),
      createdAt: formatIsoCell_(rows[i][5], true),
    });
  }

  list.sort((a, b) => (b.createdAt || '').localeCompare(a.createdAt || ''));
  return list;
}

// =====================================================================
// INTERNAL UTILITIES
// =====================================================================

function ensureSheetWithHeaders_(ss, name, headers) {
  let sheet = ss.getSheetByName(name);
  if (!sheet) {
    sheet = ss.insertSheet(name);
  }
  if (sheet.getLastRow() === 0) {
    sheet.getRange(1, 1, 1, headers.length).setValues([headers]);
    sheet.getRange(1, 1, 1, headers.length)
      .setFontWeight('bold')
      .setBackground('#12263A')
      .setFontColor('#FFFFFF');
    sheet.setFrozenRows(1);
    sheet.autoResizeColumns(1, headers.length);
  }
  return sheet;
}

function writePinHandoutSheet_(ss, rows) {
  let handout = ss.getSheetByName(CONFIG.SHEETS.PIN_HANDOUT);
  if (handout) {
    ss.deleteSheet(handout);
  }
  handout = ss.insertSheet(CONFIG.SHEETS.PIN_HANDOUT);
  handout.getRange('A1:D1').merge()
    .setValue('⚠ সতর্কবার্তা: এই শীটে অস্থায়ী পিন রয়েছে। সদস্যদের দেওয়ার পরপরই এই শীটটি সম্পূর্ণ মুছে ফেলুন!')
    .setBackground('#C0392B')
    .setFontColor('#FFFFFF')
    .setFontWeight('bold');
  handout.getRange('A2:D2').setValues([['Member ID', 'Name', 'Temporary 6-Digit PIN', 'Generated At']])
    .setFontWeight('bold')
    .setBackground('#FFF4E0');
  handout.getRange(3, 1, rows.length, 4).setValues(rows);
  handout.getRange(3, 3, rows.length, 1).setNumberFormat('@');
  handout.autoResizeColumns(1, 4);
  handout.setActiveSelection('A1');
}

function ensurePepper_() {
  const props = PropertiesService.getScriptProperties();
  let pepper = props.getProperty(CONFIG.PEPPER_PROP_KEY);
  if (!pepper) {
    pepper = `${Utilities.getUuid()}-${Utilities.getUuid()}`;
    props.setProperty(CONFIG.PEPPER_PROP_KEY, pepper);
  }
  return pepper;
}

function hashPin_(memberId, pin, salt) {
  const pepper = ensurePepper_();
  return sha256Hex_(`${pepper}:${salt}:${memberId}:${pin}`);
}

function sha256Hex_(input) {
  const bytes = Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, input, Utilities.Charset.UTF_8);
  return bytes.map((b) => {
    const hex = (b < 0 ? b + 256 : b).toString(16);
    return hex.length === 1 ? '0' + hex : hex;
  }).join('');
}

function constantTimeEquals_(a, b) {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) {
    diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  }
  return diff === 0;
}

function generateRandomPin_() {
  const num = Math.floor(100000 + Math.random() * 900000);
  return String(num);
}

function safeDriveUrl_(rawUrl) {
  if (!rawUrl) return '';
  const match = rawUrl.match(/^https:\/\/(drive|docs)\.google\.com\/[^\s]+$/i);
  return match ? rawUrl : '';
}

function appendAudit_(actorId, role, action, target, details, status) {
  try {
    const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(CONFIG.SHEETS.AUDIT);
    if (!sheet) return;
    sheet.appendRow([
      new Date().toISOString(), actorId, role, action, target, details, status,
    ]);
  } catch (_) {
    // Non-fatal
  }
}

function formatIsoCell_(val, includeTime) {
  if (!val) return '';
  if (val instanceof Date) {
    return includeTime
      ? val.toISOString()
      : Utilities.formatDate(val, Session.getScriptTimeZone(), 'yyyy-MM-dd');
  }
  return String(val).trim();
}

function jsonResponse_(payload) {
  return ContentService
    .createTextOutput(JSON.stringify(payload))
    .setMimeType(ContentService.MimeType.JSON);
}
