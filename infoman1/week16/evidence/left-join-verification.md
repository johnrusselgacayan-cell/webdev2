Week 16 - LEFT JOIN Aggregate Verification

Database: toolshare_week16_test
Account: root

Query:
SELECT m.member_id, m.name, COUNT(b.tool_id) AS borrowing_count
FROM member m
LEFT JOIN borrowing b ON m.member_id = b.member_id
GROUP BY m.member_id, m.name
ORDER BY m.member_id;

Verified results:
201 | Alex Rivera   | 2
202 | Jamie Cruz    | 1
203 | Taylor Santos | 0
207 | Casey Morgan  | 0

Expected totals matched actual totals.
Members with zero borrowings were preserved by LEFT JOIN.
COUNT(b.tool_id) correctly returned zero for unmatched rows.

Result: PASS
