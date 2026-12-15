<?php
namespace App\Models;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
class Presence extends Model
{
    use HasFactory;
    protected $fillable=['employee_id','tanggal','status','created_by','device_id'];
    protected $casts=['tanggal'=>'date'];
    public function employee(){ return $this->belongsTo(Employee::class); }
    public function device(){ return $this->belongsTo(Device::class); }
}
