(() => {
  'use strict';

  const feedbackBanner = document.getElementById('feedback-banner');
  const feedbackIcon = document.getElementById('feedback-icon');
  const feedbackText = document.getElementById('feedback-text');
  const connectionStatus = document.getElementById('connection-status');

  const formatMoney = (val) => `Rs. ${Number(val || 0).toFixed(2)}`;

  // ==================== FEEDBACK & ACCESSIBLE VALIDATION ====================

  const showFeedback = (message, isError = false) => {
    feedbackBanner.hidden = false;
    feedbackBanner.classList.toggle('is-error', isError);
    feedbackBanner.classList.toggle('is-success', !isError);
    feedbackIcon.textContent = isError ? '!' : '✓';
    feedbackText.textContent = message;
  };

  // Sync aria-invalid & aria-describedby after user interaction
  const linkError = (el, shown) => {
    const errorId = el.dataset?.error;
    if (!errorId) return;
    const ids = (el.getAttribute('aria-describedby') || '')
      .split(/\s+/)
      .filter((id) => id && id !== errorId);
    if (shown) ids.push(errorId);
    if (ids.length) el.setAttribute('aria-describedby', ids.join(' '));
    else el.removeAttribute('aria-describedby');
  };

  const supportsUserInvalid = CSS.supports('selector(:user-invalid)');
  const dirtyState = new WeakMap();

  const updateFieldAria = (el, isInvalid) => {
    if (!el.matches?.('input, select, textarea')) return;
    el.setAttribute('aria-invalid', isInvalid ? 'true' : 'false');
    if (!supportsUserInvalid) {
      el.classList.toggle('user-invalid-fallback', isInvalid);
      el.classList.toggle('user-valid-fallback', !isInvalid);
    }
    linkError(el, isInvalid);
  };

  document.querySelectorAll('input, select, textarea').forEach((el) => {
    el.setAttribute('aria-invalid', 'false');
  });

  document.addEventListener('blur', (e) => {
    const el = e.target;
    if (!el.matches?.('input')) return;
    const state = dirtyState.get(el) || { edited: false };
    if (state.edited || el.value !== '') {
      updateFieldAria(el, !el.validity.valid);
    }
  }, true);

  document.addEventListener('input', (e) => {
    const el = e.target;
    if (!el.matches?.('input')) return;
    dirtyState.set(el, { edited: true });
    if (el.getAttribute('aria-invalid') === 'true' && el.validity.valid) {
      updateFieldAria(el, false);
    }
  });

  const validateFormBeforeSubmit = (form) => {
    const controls = [...form.querySelectorAll('input')];
    let firstInvalid = null;
    for (const control of controls) {
      const valid = control.validity.valid;
      updateFieldAria(control, !valid);
      if (!valid && !firstInvalid) {
        firstInvalid = control;
      }
    }
    if (firstInvalid) {
      firstInvalid.focus();
      showFeedback('Please fix the highlighted form field before submitting.', true);
      return false;
    }
    return true;
  };

  const resetFormValidation = (form) => {
    form.reset();
    form.querySelectorAll('input').forEach((el) => {
      dirtyState.delete(el);
      el.setAttribute('aria-invalid', 'false');
      el.classList.remove('user-invalid-fallback', 'user-valid-fallback');
      linkError(el, false);
    });
  };

  // ==================== API HELPER ====================

  const apiRequest = async (url, options = {}) => {
    const res = await fetch(url, {
      headers: { 'Content-Type': 'application/json' },
      ...options
    });
    const data = await res.json();
    if (!res.ok) {
      throw new Error(data.error || 'Request failed');
    }
    return data;
  };

  // ==================== TABS ====================

  const tabButtons = document.querySelectorAll('.tab-btn');
  const tabPanels = document.querySelectorAll('.tab-panel');

  tabButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      const targetId = btn.dataset.tab;
      tabButtons.forEach((b) => {
        const active = b === btn;
        b.classList.toggle('is-active', active);
        b.setAttribute('aria-expanded', active ? 'true' : 'false');
      });
      tabPanels.forEach((panel) => {
        panel.hidden = panel.id !== targetId;
      });
    });
  });

  // ==================== SAFE DOM TABLE RENDERERS ====================

  const createCell = (text, badgeClass = '') => {
    const td = document.createElement('td');
    if (badgeClass) {
      const span = document.createElement('span');
      span.className = `badge ${badgeClass}`;
      span.textContent = text;
      td.appendChild(span);
    } else {
      td.textContent = text;
    }
    return td;
  };

  const renderEmptyRow = (tbody, colSpan, message) => {
    tbody.replaceChildren();
    const tr = document.createElement('tr');
    const td = document.createElement('td');
    td.colSpan = colSpan;
    td.className = 'empty-cell';
    td.textContent = message;
    tr.appendChild(td);
    tbody.appendChild(tr);
  };

  const renderCustomers = (customers) => {
    const tbody = document.getElementById('customers-tbody');
    const datalist = document.getElementById('customer-id-list');
    datalist.replaceChildren();

    if (!customers.length) {
      renderEmptyRow(tbody, 3, 'No customers added yet.');
      return;
    }

    tbody.replaceChildren();
    customers.forEach((c) => {
      const tr = document.createElement('tr');
      tr.append(
        createCell(c.customerId),
        createCell(c.name),
        createCell(c.phoneNumber)
      );
      tbody.appendChild(tr);

      const option = document.createElement('option');
      option.value = c.customerId;
      option.label = `${c.name} (${c.phoneNumber})`;
      datalist.appendChild(option);
    });
  };

  const renderAccounts = (accounts) => {
    const tbody = document.getElementById('accounts-tbody');
    const datalist = document.getElementById('account-number-list');
    datalist.replaceChildren();

    if (!accounts.length) {
      renderEmptyRow(tbody, 5, 'No accounts created yet.');
      return;
    }

    tbody.replaceChildren();
    accounts.forEach((a) => {
      const tr = document.createElement('tr');
      const isSavings = a.accountType.toLowerCase().includes('savings');
      tr.append(
        createCell(a.accountNumber),
        createCell(a.accountType, isSavings ? 'badge-savings' : 'badge-current'),
        createCell(`${a.customerName} (${a.customerId})`),
        createCell(formatMoney(a.balance)),
        createCell(formatMoney(a.annualInterest))
      );
      tbody.appendChild(tr);

      const option = document.createElement('option');
      option.value = a.accountNumber;
      option.label = `${a.accountType} - ${a.customerName} (${formatMoney(a.balance)})`;
      datalist.appendChild(option);
    });
  };

  const renderTransactions = (transactions) => {
    const tbody = document.getElementById('transactions-tbody');
    if (!transactions.length) {
      renderEmptyRow(tbody, 6, 'No transactions found.');
      return;
    }

    tbody.replaceChildren();
    // Show newest first
    [...transactions].reverse().forEach((t) => {
      const tr = document.createElement('tr');
      const isCredit = t.type === 'DEPOSIT' || t.type === 'TRANSFER_IN';
      tr.append(
        createCell(t.transactionId),
        createCell(t.accountNumber),
        createCell(t.type, isCredit ? 'badge-credit' : 'badge-debit'),
        createCell(formatMoney(t.amount)),
        createCell(t.timestamp),
        createCell(t.description)
      );
      tbody.appendChild(tr);
    });
  };

  const renderLoans = (loans) => {
    const tbody = document.getElementById('loans-tbody');
    if (!loans.length) {
      renderEmptyRow(tbody, 8, 'No loans approved yet.');
      return;
    }

    tbody.replaceChildren();
    loans.forEach((l) => {
      const tr = document.createElement('tr');
      tr.append(
        createCell(l.loanId),
        createCell(l.loanType),
        createCell(`${l.customerName} (${l.customerId})`),
        createCell(formatMoney(l.principalAmount)),
        createCell(`${l.annualInterestRate}% p.a.`),
        createCell(`${l.tenureMonths} mos`),
        createCell(formatMoney(l.monthlyEmi)),
        createCell(formatMoney(l.totalPayable))
      );
      tbody.appendChild(tr);
    });
  };

  const renderDetailGrid = (container, items) => {
    container.hidden = false;
    container.replaceChildren();
    const grid = document.createElement('div');
    grid.className = 'detail-grid';

    items.forEach(([label, value]) => {
      const item = document.createElement('div');
      const lbl = document.createElement('span');
      lbl.className = 'detail-item-label';
      lbl.textContent = label;
      const val = document.createElement('span');
      val.className = 'detail-item-value';
      val.textContent = value;
      item.append(lbl, val);
      grid.appendChild(item);
    });

    container.appendChild(grid);
  };

  // ==================== LOAD OVERVIEW ====================

  const refreshOverview = async () => {
    try {
      const data = await apiRequest('/api/overview');
      connectionStatus.textContent = 'Connected to Java Server';
      connectionStatus.classList.remove('is-offline');

      document.getElementById('kpi-customers').textContent = data.customers.length;
      document.getElementById('kpi-accounts').textContent = data.accounts.length;
      const totalBalance = data.accounts.reduce((sum, a) => sum + Number(a.balance), 0);
      document.getElementById('kpi-balance').textContent = formatMoney(totalBalance);
      document.getElementById('kpi-loans').textContent = data.loans.length;

      renderCustomers(data.customers);
      renderAccounts(data.accounts);
      renderTransactions(data.transactions);
      renderLoans(data.loans);
    } catch (err) {
      connectionStatus.textContent = 'Server Offline';
      connectionStatus.classList.add('is-offline');
      showFeedback(`Could not reach Java backend: ${err.message}`, true);
    }
  };

  // ==================== FORM HANDLERS ====================

  const attachFormSubmit = (formId, handler) => {
    const form = document.getElementById(formId);
    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      if (!validateFormBeforeSubmit(form)) return;

      const submitBtn = form.querySelector('button[type="submit"]');
      submitBtn.disabled = true;
      try {
        await handler(form);
      } catch (err) {
        showFeedback(err.message, true);
      } finally {
        submitBtn.disabled = false;
      }
    });
  };

  attachFormSubmit('add-customer-form', async (form) => {
    const fd = new FormData(form);
    const created = await apiRequest('/api/customers', {
      method: 'POST',
      body: JSON.stringify({
        name: fd.get('name'),
        phoneNumber: fd.get('phoneNumber')
      })
    });
    resetFormValidation(form);
    showFeedback(`Customer ${created.customerId} (${created.name}) added successfully!`);
    await refreshOverview();
  });

  attachFormSubmit('create-account-form', async (form) => {
    const fd = new FormData(form);
    const created = await apiRequest('/api/accounts', {
      method: 'POST',
      body: JSON.stringify({
        customerId: fd.get('customerId'),
        accountType: Number(fd.get('accountType')),
        initialDeposit: Number(fd.get('initialDeposit'))
      })
    });
    resetFormValidation(form);
    showFeedback(`${created.accountType} ${created.accountNumber} created with balance ${formatMoney(created.balance)}!`);
    await refreshOverview();
  });

  attachFormSubmit('lookup-account-form', async (form) => {
    const fd = new FormData(form);
    const accNo = String(fd.get('accountNumber')).trim();
    const acc = await apiRequest(`/api/accounts?accountNumber=${encodeURIComponent(accNo)}`);
    const box = document.getElementById('lookup-account-result');

    const details = [
      ['Account Number', acc.accountNumber],
      ['Account Type', acc.accountType],
      ['Customer', `${acc.customerName} (${acc.customerId})`],
      ['Phone Number', acc.phoneNumber],
      ['Current Balance', formatMoney(acc.balance)],
      ['Annual Interest', formatMoney(acc.annualInterest)]
    ];
    if (acc.minimumBalance > 0) {
      details.push(['Minimum Balance', formatMoney(acc.minimumBalance)]);
    }
    if (acc.overdraftLimit > 0) {
      details.push(['Overdraft Limit', formatMoney(acc.overdraftLimit)]);
    }

    renderDetailGrid(box, details);
    showFeedback(`Loaded details for ${acc.accountNumber}.`);
  });

  attachFormSubmit('deposit-form', async (form) => {
    const fd = new FormData(form);
    const updated = await apiRequest('/api/deposit', {
      method: 'POST',
      body: JSON.stringify({
        accountNumber: fd.get('accountNumber'),
        amount: Number(fd.get('amount'))
      })
    });
    resetFormValidation(form);
    showFeedback(`Deposit successful! New balance in ${updated.accountNumber}: ${formatMoney(updated.balance)}`);
    await refreshOverview();
  });

  attachFormSubmit('withdraw-form', async (form) => {
    const fd = new FormData(form);
    const updated = await apiRequest('/api/withdraw', {
      method: 'POST',
      body: JSON.stringify({
        accountNumber: fd.get('accountNumber'),
        amount: Number(fd.get('amount'))
      })
    });
    resetFormValidation(form);
    showFeedback(`Withdrawal successful! Remaining balance in ${updated.accountNumber}: ${formatMoney(updated.balance)}`);
    await refreshOverview();
  });

  attachFormSubmit('transfer-form', async (form) => {
    const fd = new FormData(form);
    const updatedFrom = await apiRequest('/api/transfer', {
      method: 'POST',
      body: JSON.stringify({
        fromAccount: fd.get('fromAccount'),
        toAccount: fd.get('toAccount'),
        amount: Number(fd.get('amount')),
        remark: fd.get('remark') || ''
      })
    });
    resetFormValidation(form);
    showFeedback(`Transfer completed! Remaining balance in ${updatedFrom.accountNumber}: ${formatMoney(updatedFrom.balance)}`);
    await refreshOverview();
  });

  document.getElementById('filter-txn-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const accNo = document.getElementById('txn-filter-acc').value.trim();
    try {
      const txns = await apiRequest(`/api/transactions?accountNumber=${encodeURIComponent(accNo || 'ALL')}`);
      renderTransactions(txns);
      showFeedback(accNo ? `Showing transactions for ${accNo.toUpperCase()}.` : 'Showing all transactions.');
    } catch (err) {
      showFeedback(err.message, true);
    }
  });

  document.getElementById('txn-show-all-btn').addEventListener('click', async () => {
    document.getElementById('txn-filter-acc').value = '';
    try {
      const txns = await apiRequest('/api/transactions?accountNumber=ALL');
      renderTransactions(txns);
      showFeedback('Showing all transactions.');
    } catch (err) {
      showFeedback(err.message, true);
    }
  });

  attachFormSubmit('apply-loan-form', async (form) => {
    const fd = new FormData(form);
    const loan = await apiRequest('/api/loans', {
      method: 'POST',
      body: JSON.stringify({
        customerId: fd.get('customerId'),
        loanType: Number(fd.get('loanType')),
        principalAmount: Number(fd.get('principalAmount')),
        tenureMonths: Number(fd.get('tenureMonths'))
      })
    });
    resetFormValidation(form);
    showFeedback(`${loan.loanType} (${loan.loanId}) approved! Monthly EMI: ${formatMoney(loan.monthlyEmi)}`);
    await refreshOverview();
  });

  attachFormSubmit('emi-calc-form', async (form) => {
    const fd = new FormData(form);
    const result = await apiRequest('/api/emi', {
      method: 'POST',
      body: JSON.stringify({
        loanType: Number(fd.get('loanType')),
        principalAmount: Number(fd.get('principalAmount')),
        tenureMonths: Number(fd.get('tenureMonths'))
      })
    });
    const box = document.getElementById('emi-result-box');
    renderDetailGrid(box, [
      ['Loan Type', result.loanType],
      ['Interest Rate', `${result.annualInterestRate}% p.a.`],
      ['Principal', formatMoney(result.principalAmount)],
      ['Tenure', `${result.tenureMonths} months`],
      ['Monthly EMI', formatMoney(result.monthlyEmi)],
      ['Total Interest', formatMoney(result.totalInterest)],
      ['Total Payable', formatMoney(result.totalPayable)]
    ]);
    showFeedback(`Estimated Monthly EMI: ${formatMoney(result.monthlyEmi)}`);
  });

  document.getElementById('refresh-btn').addEventListener('click', refreshOverview);

  // Initial load
  refreshOverview();
})();
