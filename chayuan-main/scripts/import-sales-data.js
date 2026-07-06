import fs from 'fs';
import path from 'path';
import axios from 'axios';

const BASE_URL = 'http://localhost:3000/api/admin/data/sales'; // 如后端端口变更，请修改此处
// 允许通过命令行参数指定数据文件： node scripts/import-sales-data.js <数据文件路径>
const inputArg = process.argv[2];
const DATA_FILE = inputArg ? path.resolve(process.cwd(), inputArg) : path.resolve(process.cwd(), 'sales_demo_data.json');
const OVERWRITE_EXISTING = true; // true=存在则更新，false=存在则跳过

async function findExisting(category, product_name, sale_date) {
  const params = { category, product_name, sale_date, pageIndex: 0, pageSize: 1 };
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
  const records = JSON.parse(raw);
  console.log(`读取到 ${records.length} 条记录，开始导入到 sales_data ...`);

  let created = 0;
  let updated = 0;
  let skipped = 0;

  for (const rec of records) {
    const { category, product_name, sale_date } = rec;
    try {
      const existing = await findExisting(category, product_name, sale_date);
      if (existing) {
        if (OVERWRITE_EXISTING) {
          await updateRecord(existing.id, rec);
          updated++;
          console.log(`[更新] ${category} - ${product_name} (${sale_date})`);
        } else {
          skipped++;
          console.log(`[跳过] 已存在：${category} - ${product_name} (${sale_date})`);
        }
      } else {
        await createRecord(rec);
        created++;
        console.log(`[新增] ${category} - ${product_name} (${sale_date})`);
      }
    } catch (err) {
      console.error(`[失败] ${category} - ${product_name}:`, err?.response?.data || err.message);
    }
  }

  console.log(`完成：新增 ${created}，更新 ${updated}，跳过 ${skipped}`);
}

main().catch(e => {
  console.error('导入过程出错：', e);
  process.exit(1);
});