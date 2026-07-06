import fs from 'fs';
import path from 'path';
import axios from 'axios';

const BASE_URL = 'http://localhost:3000/api/admin/data/home'; // 如后端端口变更，请修改此处
const DATA_FILE = path.resolve(process.cwd(), 'data', 'home_data.json');
const OVERWRITE_EXISTING = true; // true=存在则更新，false=存在则跳过

async function findExisting(category, name) {
  const params = { category, name, pageIndex: 0, pageSize: 1 };
  const { data } = await axios.get(BASE_URL, { params });
  if (Array.isArray(data) && data.length > 0) return data[0];
  return null;
}

async function createRecord(rec) {
  await axios.post(BASE_URL, rec, { headers: { 'Content-Type': 'application/json' } });
}

async function updateRecord(id, rec) {
  await axios.put(`${BASE_URL}/${id}`, rec, { headers: { 'Content-Type': 'application/json' } });
}

async function main() {
  if (!fs.existsSync(DATA_FILE)) {
    console.error(`数据文件不存在: ${DATA_FILE}`);
    process.exit(1);
  }
  const raw = fs.readFileSync(DATA_FILE, 'utf-8');
  const payload = JSON.parse(raw);
  const records = payload.records || [];
  console.log(`读取到 ${records.length} 条记录，开始导入到 home_data ...`);

  let created = 0;
  let updated = 0;
  let skipped = 0;

  for (const rec of records) {
    const { category, name } = rec;
    try {
      const existing = await findExisting(category, name);
      if (existing) {
        if (OVERWRITE_EXISTING) {
          await updateRecord(existing.id, rec);
          updated++;
          console.log(`[更新] ${category} - ${name}`);
        } else {
          skipped++;
          console.log(`[跳过] 已存在：${category} - ${name}`);
        }
      } else {
        await createRecord(rec);
        created++;
        console.log(`[新增] ${category} - ${name}`);
      }
    } catch (err) {
      console.error(`[失败] ${category} - ${name}:`, err?.response?.data || err.message);
    }
  }

  console.log(`完成：新增 ${created}，更新 ${updated}，跳过 ${skipped}`);
}

main().catch(e => {
  console.error('导入过程出错：', e);
  process.exit(1);
});