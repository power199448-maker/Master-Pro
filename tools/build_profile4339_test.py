import unittest
from build_profile4339 import summarize

def row(task, time, result='Did Work'):
    return f'<tr><td class="indentPath">{task}</td><td>{time}</td><td>{result}</td></tr>'

class ProfileTest(unittest.TestCase):
    def test_order_and_units(self):
        self.assertEqual(summarize(row(':app:a','1m2.350s')+row(':app:b','1h 1m 1.2s')+row(':app:c','2.0s')), [(':app:b',3661.2),(':app:a',62.35),(':app:c',2.)])
    def test_ignore_non_tasks_and_bad_data(self):
        self.assertEqual(summarize(row('Build total','5s')+row(':app:bad','secret')+row(':bad|name','1s')+row(':app:ok','0.0s')), [(':app:ok',0.)])
    def test_nested_and_entities(self):
        self.assertEqual(summarize(row(':app:<b>minifyReleaseWithR8</b>','4.5s')+row(':app:&lt;x&gt;','2s')), [(':app:minifyReleaseWithR8',4.5)])
    def test_top_ten_and_deduplication(self):
        data=''.join(row(f':app:t{i}',f'{i}s') for i in range(20))+row(':app:t0','100s')
        tasks=summarize(data);self.assertEqual(len(tasks),10);self.assertEqual(tasks[0],(':app:t0',100.));self.assertEqual(tasks[-1],(':app:t11',11.))
    def test_empty(self):
        self.assertEqual(summarize('<html><p>No data</p></html>'),[])
if __name__ == '__main__': unittest.main()
